package sgt.proyecto.sgtuconstruccion.servicios;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import sgt.proyecto.sgtuconstruccion.modelo.EstadoTurno;
import sgt.proyecto.sgtuconstruccion.modelo.Turno;
import sgt.proyecto.sgtuconstruccion.modelo.Ventanilla;

/**
 * Administra los turnos pendientes, las tres ventanillas y los archivos CSV.
 */
public class ServicioTurnos {
    /** Duración mínima de atención en segundos. */
    public static final int MIN_TIEMPO_ATENCION = 10;
    /** Duración máxima de atención en segundos. */
    public static final int MAX_TIEMPO_ATENCION = 60;

    /** Cola de turnos (en espera y en atención). */
    private final List<Turno> cola = new ArrayList<>();
    /** Turnos ya atendidos. */
    private final List<Turno> terminados = new ArrayList<>();
    /** Servicio de ventanillas delegado. */
    private final ServicioVentanillas servicioVentanillas;
    /** Archivo de turnos pendientes. */
    private final Path archivoPendientes;
    /** Archivo de turnos terminados. */
    private final Path archivoTerminados;
    /** Archivo de turnos cancelados. */
    private final Path archivoCancelados;
    /** Siguiente id numérico a asignar. */
    private long siguienteId = 1;
    /** Siguiente número de secuencia a asignar. */
    private long siguienteSecuencia = 1;
    /** Turnos cancelados. */
    private final List<Turno> cancelados = new ArrayList<>();
    /** Generador de tiempos aleatorios de atención. */
    private final Random random = new Random();
    /** Conjunto de turnos con finalización programada. */
    private final Set<String> atencionesProgramadas = new HashSet<>();
    /** Listeners notificados ante cambios. */
    private final List<Runnable> changeListeners = new ArrayList<>();
    /** Indica si se está auto-asignando para evitar reentrancia. */
    private boolean autoAsignando = false;

    /**
     * Crea el servicio usando un servicio de ventanillas por defecto.
     *
     * @param directorioDatos directorio donde se guardarán los archivos CSV
     * @throws IOException si no se puede crear el directorio o cargar los archivos
     */
    public ServicioTurnos(Path directorioDatos) throws IOException {
        this(directorioDatos, new ServicioVentanillas());
    }

    /**
     * Crea el servicio con el directorio de datos y el servicio de ventanillas indicados.
     *
     * @param directorioDatos      directorio donde se guardarán los archivos CSV;
     *                             no puede ser {@code null}
     * @param servicioVentanillas  servicio de ventanillas; no puede ser {@code null}
     * @throws IOException           si no se puede crear el directorio o cargar los archivos
     * @throws IllegalArgumentException si algún parámetro es {@code null}
     */
    public ServicioTurnos(Path directorioDatos, ServicioVentanillas servicioVentanillas)
            throws IOException {
        if (directorioDatos == null) {
            throw new IllegalArgumentException("El directorio de datos es obligatorio");
        }
        if (servicioVentanillas == null) {
            throw new IllegalArgumentException("El servicio de ventanillas es obligatorio");
        }
        this.servicioVentanillas = servicioVentanillas;
        Files.createDirectories(directorioDatos);
        archivoPendientes = directorioDatos.resolve("turnos_pendientes.csv");
        archivoTerminados = directorioDatos.resolve("turnos_terminados.csv");
        archivoCancelados = directorioDatos.resolve("turnos_cancelados.csv");
        cargarArchivos();
    }

    /**
     * Carga los archivos CSV existentes y recalcula los contadores y el estado de las ventanillas.
     *
     * @throws IOException si ocurre un error de E/S
     */
    private void cargarArchivos() throws IOException {
        cola.clear();
        terminados.clear();
        cancelados.clear();
        cola.addAll(leerArchivo(archivoPendientes));
        terminados.addAll(leerArchivo(archivoTerminados));
        cancelados.addAll(leerArchivo(archivoCancelados));
        // recalcular contadores
        long maxId = 0;
        long maxSeq = 0;
        for (Turno t : todos()) {
            try {
                long idNum = Long.parseLong(t.getId().replaceAll("[^0-9]", ""));
                if (idNum > maxId) {
                    maxId = idNum;
                }
            } catch (NumberFormatException ignored) {
                // Sin id numérico: se ignora.
            }
            if (t.getSecuencia() > maxSeq) {
                maxSeq = t.getSecuencia();
            }
        }
        siguienteId = maxId + 1;
        siguienteSecuencia = maxSeq + 1;
        // restaurar ventanillas ocupadas y reiniciar su temporizador aleatorio
        for (Turno t : cola) {
            if (t.getEstado() == EstadoTurno.EN_ATENCION && t.getVentanilla() != null) {
                try {
                    servicioVentanillas.asignar(t, t.getVentanilla());
                } catch (IllegalStateException ignored) {
                    // ya ocupada, ignorar
                }
                if (atencionesProgramadas.add(t.getId())) {
                    programarFinalizacion(t.getId(), t.getVentanilla(), segundosAleatorios());
                }
            }
        }
        intentarAutoAsignacion();
    }

    /**
     * Lee un archivo CSV y devuelve la lista de turnos contenidos.
     *
     * @param archivo ruta del archivo a leer
     * @return lista de turnos leídos (vacía si no existe o falla)
     */
    private List<Turno> leerArchivo(Path archivo) {
        List<Turno> resultado = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return resultado;
        }
        try {
            List<String> lineas = Files.readAllLines(archivo);
            if (lineas.isEmpty()) {
                return resultado;
            }
            // encabezado
            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i);
                if (linea.isBlank()) {
                    continue;
                }
                String[] c = linea.split(",", -1);
                if (c.length < 5) {
                    continue;
                }
                String id = c[0].trim();
                long seq = Long.parseLong(c[1].trim());
                LocalDateTime fecha = LocalDateTime.parse(c[2].trim());
                EstadoTurno estado = EstadoTurno.valueOf(c[3].trim());
                String vent = c[4].isBlank() ? null : c[4].trim();
                resultado.add(new Turno(id, seq, fecha, estado, vent));
            }
        } catch (Exception ignored) {
            // si falla, dejar vacío
        }
        return resultado;
    }

    /**
     * Registra un nuevo turno en espera y persiste los datos.
     *
     * <p>Si hay una ventanilla libre, el turno se autoasigna y se devuelve ya en estado
     * {@link EstadoTurno#EN_ATENCION}.
     *
     * @return el turno registrado con su estado actual
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized Turno registrarTurno() throws IOException {
        String id = "T" + siguienteId++;
        Turno turno = new Turno(id, siguienteSecuencia++, LocalDateTime.now(),
                EstadoTurno.EN_ESPERA, null);
        cola.add(turno);
        guardarArchivos();
        intentarAutoAsignacion();
        notificarCambio();
        Turno actual = buscarEnCola(id);
        return actual != null ? actual : turno;
    }

    /**
     * Busca en la cola (espera y atención) el turno con el id indicado.
     *
     * @param id id del turno
     * @return el turno actual, o {@code null} si no está en la cola
     */
    private Turno buscarEnCola(String id) {
        for (Turno t : cola) {
            if (t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    /**
     * Asigna el turno en espera de menor secuencia a la ventanilla elegida.
     *
     * @param ventanillaId id de la ventanilla (por ejemplo {@code "V01"})
     * @return el turno asignado, o {@code null} si no hay turnos en espera
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized Turno asignarTurno(String ventanillaId) throws IOException {
        servicioVentanillas.validarDisponible(ventanillaId);
        Turno siguiente = null;
        for (Turno t : cola) {
            if (t.getEstado() == EstadoTurno.EN_ESPERA && t.getVentanilla() == null) {
                if (siguiente == null || t.getSecuencia() < siguiente.getSecuencia()) {
                    siguiente = t;
                }
            }
        }
        if (siguiente == null) {
            return null;
        }
        Turno actualizado = siguiente.conEstado(EstadoTurno.EN_ATENCION, ventanillaId);
        int idx = cola.indexOf(siguiente);
        if (idx >= 0) {
            cola.set(idx, actualizado);
        }
        servicioVentanillas.asignar(actualizado, ventanillaId);
        guardarArchivos();
        if (atencionesProgramadas.add(actualizado.getId())) {
            programarFinalizacion(actualizado.getId(), ventanillaId, segundosAleatorios());
        }
        intentarAutoAsignacion();
        notificarCambio();
        return actualizado;
    }

    /**
     * Finaliza la atención de un turno, moviéndolo a la lista de terminados.
     *
     * @param turno turno a finalizar
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized void finalizarTurno(Turno turno) throws IOException {
        if (turno == null) {
            return;
        }
        Turno objetivo = null;
        for (Turno t : cola) {
            if (t.getId().equals(turno.getId()) && t.getEstado() == EstadoTurno.EN_ATENCION) {
                objetivo = t;
                break;
            }
        }
        if (objetivo == null) {
            return;
        }
        if (objetivo.getVentanilla() == null) {
            return;
        }
        Ventanilla v = null;
        for (Ventanilla vv : servicioVentanillas.consultarVentanillas()) {
            if (vv.getId().equals(objetivo.getVentanilla())) {
                v = vv;
            }
        }
        if (v == null
                || v.getTurnoActual() == null
                || !v.getTurnoActual().getId().equals(objetivo.getId())) {
            return;
        }

        cola.remove(objetivo);
        atencionesProgramadas.remove(objetivo.getId());
        Turno atendido = objetivo.conEstado(EstadoTurno.ATENDIDO, objetivo.getVentanilla());
        terminados.add(atendido);
        servicioVentanillas.liberar(atendido);
        guardarArchivos();
        intentarAutoAsignacion();
        notificarCambio();
    }

    /**
     * Asigna el turno en espera de menor secuencia a la ventanilla elegida (id numérico).
     *
     * @param ventanillaId número de la ventanilla
     * @return el turno asignado, o {@code null} si no hay turnos en espera
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized Turno asignarTurno(int ventanillaId) throws IOException {
        return asignarTurno(String.format("V%02d", ventanillaId));
    }

    /**
     * Finaliza la atención de la ventanilla indicada por número.
     *
     * @param ventanillaId número de la ventanilla
     * @return el turno finalizado, o {@code null} si no había atención activa
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized Turno finalizarAtencion(int ventanillaId) throws IOException {
        return finalizarAtencion(String.format("V%02d", ventanillaId));
    }

    /**
     * Finaliza por ventanilla: busca el turno en atención en esa ventanilla.
     *
     * @param ventanillaId id de la ventanilla
     * @return el turno finalizado, o {@code null} si no había atención activa
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized Turno finalizarAtencion(String ventanillaId) throws IOException {
        Turno objetivo = null;
        for (Turno t : cola) {
            if (t.getEstado() == EstadoTurno.EN_ATENCION
                    && ventanillaId.equals(t.getVentanilla())) {
                objetivo = t;
                break;
            }
        }
        if (objetivo == null) {
            return null;
        }
        finalizarTurno(objetivo);
        return objetivo;
    }

    /**
     * Finaliza automáticamente solo si el turno en atención sigue siendo el mismo.
     *
     * @param ventanillaId id de la ventanilla
     * @param turnoId      id del turno esperado
     * @return {@code true} si se finalizó; {@code false} en caso contrario
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized boolean finalizarSiCoincide(String ventanillaId, String turnoId)
            throws IOException {
        Turno objetivo = null;
        for (Turno t : cola) {
            if (t.getEstado() == EstadoTurno.EN_ATENCION
                    && ventanillaId.equals(t.getVentanilla())
                    && t.getId().equals(turnoId)) {
                objetivo = t;
                break;
            }
        }
        if (objetivo == null) {
            atencionesProgramadas.remove(turnoId);
            return false;
        }
        finalizarTurno(objetivo);
        return true;
    }

    /**
     * Genera una duración de atención aleatoria entre {@link #MIN_TIEMPO_ATENCION}
     * y {@link #MAX_TIEMPO_ATENCION} segundos (ambos inclusive).
     *
     * @return segundos aleatorios de atención
     */
    private int segundosAleatorios() {
        int rango = MAX_TIEMPO_ATENCION - MIN_TIEMPO_ATENCION + 1;
        return random.nextInt(rango) + MIN_TIEMPO_ATENCION;
    }

    /**
     * Indica si un turno tiene programada su finalización automática.
     *
     * @param turnoId id del turno
     * @return {@code true} si ya hay una finalización programada para el turno
     */
    boolean estaAtencionProgramada(String turnoId) {
        return atencionesProgramadas.contains(turnoId);
    }

    /**
     * Programa la finalización automática de la atención tras un número de segundos.
     *
     * @param turnoId      id del turno
     * @param ventanillaId id de la ventanilla
     * @param segundos     segundos de espera antes de finalizar
     */
    private void programarFinalizacion(String turnoId, String ventanillaId, int segundos) {
        Thread hilo = new Thread(() -> {
            try {
                Thread.sleep(segundos * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                finalizarSiCoincide(ventanillaId, turnoId);
            } catch (IOException e) {
                // Persistencia fallida: no se reporta éxito; el turno permanece en atención.
            }
            notificarCambio();
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    /**
     * Agrega un listener a notificar ante cambios.
     *
     * @param listener listener a agregar; si es {@code null} se ignora
     */
    public void agregarListener(Runnable listener) {
        if (listener != null) {
            changeListeners.add(listener);
        }
    }

    /**
     * Elimina un listener de la lista de notificación.
     *
     * @param listener listener a eliminar
     */
    public void removerListener(Runnable listener) {
        changeListeners.remove(listener);
    }

    /**
     * Notifica a todos los listeners registrados.
     */
    private void notificarCambio() {
        for (Runnable r : new ArrayList<>(changeListeners)) {
            try {
                r.run();
            } catch (Exception ignored) {
                // Evitar que un listener rompa la notificación.
            }
        }
    }

    /**
     * Cancela un turno únicamente si está en espera.
     *
     * @param turno turno a cancelar; no puede ser {@code null}
     * @throws IOException            si ocurre un error de persistencia
     * @throws IllegalArgumentException si {@code turno} es {@code null} o no está en espera
     */
    public synchronized void cancelarTurno(Turno turno) throws IOException {
        if (turno == null) {
            throw new IllegalArgumentException("El turno es obligatorio");
        }
        Turno objetivo = null;
        for (Turno t : cola) {
            if (t.getId().equals(turno.getId())) {
                objetivo = t;
                break;
            }
        }
        if (objetivo == null || objetivo.getEstado() != EstadoTurno.EN_ESPERA) {
            throw new IllegalArgumentException("El turno no está en espera y no puede cancelarse");
        }
        cola.remove(objetivo);
        atencionesProgramadas.remove(objetivo.getId());
        Turno cancelado = objetivo.conEstado(EstadoTurno.CANCELADO, null);
        cancelados.add(cancelado);
        guardarArchivos();
        notificarCambio();
    }

    /**
     * Cancela un turno por su id.
     *
     * @param id id del turno a cancelar
     * @return {@code true} si se canceló; {@code false} si no se encontró en espera
     * @throws IOException si ocurre un error de persistencia
     */
    public synchronized boolean cancelarTurnoPorId(String id) throws IOException {
        for (Turno t : cola) {
            if (t.getId().equals(id) && t.getEstado() == EstadoTurno.EN_ESPERA) {
                cancelarTurno(t);
                return true;
            }
        }
        return false;
    }

    /**
     * Intenta auto-asignar turnos en espera a ventanillas libres.
     */
    public synchronized void intentarAutoAsignacion() {
        if (autoAsignando) {
            return;
        }
        autoAsignando = true;
        try {
            boolean cambio = true;
            while (cambio) {
                cambio = false;
                String ventanillaLibre = null;
                for (Ventanilla v : servicioVentanillas.consultarVentanillas()) {
                    if ("LIBRE".equals(v.getEstado())) {
                        ventanillaLibre = v.getId();
                        break;
                    }
                }
                if (ventanillaLibre == null) {
                    break;
                }

                Turno siguiente = null;
                for (Turno t : cola) {
                    if (t.getEstado() == EstadoTurno.EN_ESPERA && t.getVentanilla() == null) {
                        if (siguiente == null || t.getSecuencia() < siguiente.getSecuencia()) {
                            siguiente = t;
                        }
                    }
                }
                if (siguiente == null) {
                    break;
                }

                try {
                    Turno asignado = asignarTurno(ventanillaLibre);
                    if (asignado != null) {
                        cambio = true;
                    } else {
                        break;
                    }
                } catch (Exception e) {
                    break;
                }
            }
        } finally {
            autoAsignando = false;
        }
    }

    /**
     * Consulta la cola de turnos en espera ordenados por secuencia.
     *
     * @return lista inmodificable de turnos en espera
     */
    public synchronized List<Turno> consultarCola() {
        List<Turno> enEspera = new ArrayList<>();
        for (Turno t : cola) {
            if (t.getEstado() == EstadoTurno.EN_ESPERA) {
                enEspera.add(t);
            }
        }
        enEspera.sort(Comparator.comparingLong(Turno::getSecuencia));
        return Collections.unmodifiableList(enEspera);
    }

    /**
     * Consulta los turnos actualmente en atención.
     *
     * @return lista inmodificable de turnos en atención
     */
    public synchronized List<Turno> consultarTodosEnAtencion() {
        List<Turno> res = new ArrayList<>();
        for (Turno t : cola) {
            if (t.getEstado() == EstadoTurno.EN_ATENCION) {
                res.add(t);
            }
        }
        return Collections.unmodifiableList(res);
    }

    /**
     * Consulta las ventanillas.
     *
     * @return lista de ventanillas
     */
    public synchronized List<Ventanilla> consultarVentanillas() {
        return servicioVentanillas.consultarVentanillas();
    }

    /**
     * Consulta los turnos terminados.
     *
     * @return lista inmodificable de turnos terminados
     */
    public synchronized List<Turno> consultarTerminados() {
        return Collections.unmodifiableList(new ArrayList<>(terminados));
    }

    /**
     * Consulta los turnos cancelados.
     *
     * @return lista inmodificable de turnos cancelados
     */
    public synchronized List<Turno> consultarCancelados() {
        return Collections.unmodifiableList(new ArrayList<>(cancelados));
    }

    /**
     * Consulta el historial completo de turnos ordenado por secuencia.
     *
     * @return lista inmodificable con todos los turnos
     */
    public synchronized List<Turno> consultarHistorial() {
        List<Turno> todos = new ArrayList<>();
        todos.addAll(cola);
        todos.addAll(terminados);
        todos.addAll(cancelados);
        todos.sort(Comparator.comparingLong(Turno::getSecuencia));
        return Collections.unmodifiableList(todos);
    }

    /**
     * Devuelve todos los turnos (cola, terminados y cancelados).
     *
     * @return lista con todos los turnos
     */
    private List<Turno> todos() {
        List<Turno> todos = new ArrayList<>();
        todos.addAll(cola);
        todos.addAll(terminados);
        todos.addAll(cancelados);
        return todos;
    }

    /**
     * Persiste todos los archivos CSV.
     *
     * @throws IOException si ocurre un error de E/S
     */
    private void guardarArchivos() throws IOException {
        escribir(archivoPendientes, cola);
        escribir(archivoTerminados, terminados);
        escribir(archivoCancelados, cancelados);
    }

    /**
     * Escribe la lista de turnos en el archivo indicado en formato CSV.
     *
     * @param archivo archivo de destino
     * @param turnos  turnos a escribir
     * @throws IOException si ocurre un error de E/S
     */
    private void escribir(Path archivo, Iterable<Turno> turnos) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add("id,secuencia,fechaHoraRegistro,estado,ventanilla");
        for (Turno t : turnos) {
            lineas.add(t.getId() + "," + t.getSecuencia() + "," + t.getFechaRegistro()
                    + "," + t.getEstado().name() + ","
                    + (t.getVentanilla() == null ? "" : t.getVentanilla()));
        }
        Files.write(archivo, lineas,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

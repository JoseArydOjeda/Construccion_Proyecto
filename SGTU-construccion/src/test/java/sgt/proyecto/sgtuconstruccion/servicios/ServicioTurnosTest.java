package sgt.proyecto.sgtuconstruccion.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sgt.proyecto.sgtuconstruccion.modelo.EstadoTurno;
import sgt.proyecto.sgtuconstruccion.modelo.Turno;
import sgt.proyecto.sgtuconstruccion.modelo.Ventanilla;

/**
 * Pruebas unitarias de {@link ServicioTurnos}.
 *
 * <p>No se espera la finalización automática (10 a 60 segundos); las pruebas usan
 * las operaciones síncronas para mantenerlas rápidas y deterministas.
 */
class ServicioTurnosTest {

    /** Directorio temporal para los archivos de datos de cada prueba. */
    @TempDir
    Path carpeta;

    /** Servicio bajo prueba. */
    private ServicioTurnos servicio;

    /**
     * Crea el servicio con un directorio limpio antes de cada prueba.
     *
     * @throws IOException si no se puede preparar el directorio
     */
    @BeforeEach
    void preparar() throws IOException {
        servicio = new ServicioTurnos(carpeta);
    }

    /**
     * Verifica que el primer turno se asigne automáticamente a una ventanilla libre
     * y que el turno devuelto refleje el estado actualizado.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void registrarTurnoAsignaAutomaticamente() throws IOException {
        Turno creado = servicio.registrarTurno();

        assertEquals("T1", creado.getId());
        assertEquals(EstadoTurno.EN_ATENCION, creado.getEstado());
        assertEquals("V01", creado.getVentanilla());
        assertEquals(1, servicio.consultarTodosEnAtencion().size());
        assertTrue(servicio.consultarCola().isEmpty());
        assertEquals("OCUPADA", servicio.consultarVentanillas().get(0).getEstado());
    }

    /**
     * Verifica que el cuarto turno quede en espera cuando no hay ventanillas libres.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void registrarCuartoTurnoQuedaEnEspera() throws IOException {
        ocuparTresVentanillas();

        Turno cuarto = servicio.registrarTurno();

        assertEquals("T4", cuarto.getId());
        assertEquals(EstadoTurno.EN_ESPERA, cuarto.getEstado());
        assertNull(cuarto.getVentanilla());
        assertEquals(List.of("T4"), ids(servicio.consultarCola()));
    }

    /**
     * Verifica que la cola respete el orden de llegada (FIFO).
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void laColaRespetaElOrdenDeLlegada() throws IOException {
        ocuparTresVentanillas();
        servicio.registrarTurno();
        servicio.registrarTurno();

        List<Turno> cola = servicio.consultarCola();

        assertEquals(List.of("T4", "T5"), ids(cola));
        assertEquals(4, cola.get(0).getSecuencia());
        assertEquals(5, cola.get(1).getSecuencia());
    }

    /**
     * Verifica que al liberar una ventanilla se asigne el turno en espera más antiguo.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void alLiberarVentanillaSeAsignaElTurnoMasAntiguo() throws IOException {
        ocuparTresVentanillas();
        servicio.registrarTurno();
        servicio.registrarTurno();

        assertEquals("T1", servicio.finalizarAtencion("V01").getId());
        assertEquals("T4", servicio.finalizarAtencion("V01").getId());
        assertEquals("T5", servicio.finalizarAtencion("V01").getId());
    }

    /**
     * Verifica que sin turnos en espera la asignación manual devuelva nulo.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void asignarSinTurnosEnEsperaDevuelveNulo() throws IOException {
        assertNull(servicio.asignarTurno("V01"));
    }

    /**
     * Verifica que no se pueda asignar una ventanilla ocupada.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void asignarVentanillaOcupadaLanzaIllegalState() throws IOException {
        servicio.registrarTurno();

        assertThrows(IllegalStateException.class, () -> servicio.asignarTurno("V01"));
    }

    /**
     * Verifica que finalizar atención mueva el turno a terminados y libere la ventanilla.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void finalizarAtencionMueveATerminadosYLiberaLaVentanilla() throws IOException {
        Turno turno = servicio.registrarTurno();

        Turno finalizado = servicio.finalizarAtencion("V01");

        assertEquals(turno.getId(), finalizado.getId());
        assertEquals(1, servicio.consultarTerminados().size());
        assertEquals(EstadoTurno.ATENDIDO, servicio.consultarTerminados().get(0).getEstado());
        assertEquals("LIBRE", servicio.consultarVentanillas().get(0).getEstado());
    }

    /**
     * Verifica que finalizar una ventanilla sin atención devuelva nulo.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void finalizarAtencionSinAtencionDevuelveNulo() throws IOException {
        assertNull(servicio.finalizarAtencion("V01"));
    }

    /**
     * Verifica que finalizar un turno nulo no haga nada.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void finalizarTurnoNuloNoHaceNada() throws IOException {
        servicio.finalizarTurno(null);

        assertTrue(servicio.consultarTerminados().isEmpty());
    }

    /**
     * Verifica que la finalización automática solo actúe si coinciden ventanilla y turno.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void finalizarSiCoincideSoloConElTurnoCorrecto() throws IOException {
        servicio.registrarTurno();

        assertFalse(servicio.finalizarSiCoincide("V02", "T1"));
        assertFalse(servicio.finalizarSiCoincide("V01", "T2"));
        assertTrue(servicio.finalizarSiCoincide("V01", "T1"));
        assertEquals(EstadoTurno.ATENDIDO, servicio.consultarTerminados().get(0).getEstado());
        assertFalse(servicio.finalizarSiCoincide("V01", "T1"));
    }

    /**
     * Verifica que se cancele un turno que está en espera.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void cancelarTurnoEnEspera() throws IOException {
        ocuparTresVentanillas();
        servicio.registrarTurno();

        assertTrue(servicio.cancelarTurnoPorId("T4"));

        assertEquals(1, servicio.consultarCancelados().size());
        assertEquals(EstadoTurno.CANCELADO, servicio.consultarCancelados().get(0).getEstado());
        assertTrue(servicio.consultarCola().isEmpty());
    }

    /**
     * Verifica que no se pueda cancelar un turno que está en atención.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void cancelarTurnoEnAtencionLanzaIllegalArgument() throws IOException {
        Turno turno = servicio.registrarTurno();

        assertThrows(IllegalArgumentException.class, () -> servicio.cancelarTurno(turno));
        assertFalse(servicio.cancelarTurnoPorId(turno.getId()));
    }

    /**
     * Verifica que cancelar un id inexistente devuelva falso.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void cancelarTurnoInexistenteDevuelveFalso() throws IOException {
        assertFalse(servicio.cancelarTurnoPorId("T99"));
    }

    /**
     * Verifica que cancelar un turno nulo lance una excepción.
     */
    @Test
    void cancelarTurnoNuloLanzaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> servicio.cancelarTurno(null));
    }

    /**
     * Verifica que el historial una cola, terminados y cancelados ordenados por secuencia.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void elHistorialEstaOrdenadoPorSecuencia() throws IOException {
        ocuparTresVentanillas();
        servicio.registrarTurno();
        servicio.cancelarTurnoPorId("T4");
        servicio.finalizarAtencion("V01");

        assertEquals(List.of("T1", "T2", "T3", "T4"), ids(servicio.consultarHistorial()));
    }

    /**
     * Verifica que la persistencia restaure el estado y los contadores al recargar.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void laPersistenciaRestauraEstadoYContadores() throws IOException {
        ocuparTresVentanillas();
        servicio.registrarTurno();
        servicio.registrarTurno();
        servicio.cancelarTurnoPorId("T5");
        servicio.finalizarAtencion("V03");

        ServicioTurnos recargado = new ServicioTurnos(carpeta);

        assertEquals(List.of("T1", "T2", "T4"), ids(recargado.consultarTodosEnAtencion()));
        assertEquals(List.of("T3"), ids(recargado.consultarTerminados()));
        assertEquals(List.of("T5"), ids(recargado.consultarCancelados()));
        assertTrue(recargado.consultarVentanillas().stream()
                .allMatch(v -> "OCUPADA".equals(v.getEstado())));
        assertEquals("T6", recargado.registrarTurno().getId());
    }

    /**
     * Verifica que al recargar se reinicie el temporizador aleatorio de los turnos
     * que quedaron en atención, para que puedan finalizarse automáticamente.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void alRecargarSeReiniciaElTemporizadorDeLasAtenciones() throws IOException {
        ocuparTresVentanillas();

        ServicioTurnos recargado = new ServicioTurnos(carpeta);

        List<Turno> enAtencion = recargado.consultarTodosEnAtencion();
        assertEquals(3, enAtencion.size());
        for (Turno t : enAtencion) {
            assertTrue(recargado.estaAtencionProgramada(t.getId()),
                    "El turno " + t.getId() + " debe tener su temporizador reiniciado");
        }
    }

    /**
     * Verifica que las listas consultadas sean inmodificables.
     */
    @Test
    void lasListasConsultadasSonInmodificables() {
        Turno turno = new Turno("T9", 9, LocalDateTime.now(), EstadoTurno.EN_ESPERA, null);

        assertThrows(UnsupportedOperationException.class,
                () -> servicio.consultarCola().add(turno));
        assertThrows(UnsupportedOperationException.class,
                () -> servicio.consultarTodosEnAtencion().add(turno));
        assertThrows(UnsupportedOperationException.class,
                () -> servicio.consultarTerminados().add(turno));
        assertThrows(UnsupportedOperationException.class,
                () -> servicio.consultarCancelados().add(turno));
        assertThrows(UnsupportedOperationException.class,
                () -> servicio.consultarHistorial().add(turno));
    }

    /**
     * Verifica que el constructor rechace parámetros nulos.
     */
    @Test
    void elConstructorRechazaParametrosNulos() {
        assertThrows(IllegalArgumentException.class, () -> new ServicioTurnos(null));
        assertThrows(IllegalArgumentException.class, () -> new ServicioTurnos(carpeta, null));
    }

    /**
     * Verifica que el constructor falle si el directorio no se puede crear.
     *
     * @throws IOException si no se puede preparar el archivo de bloqueo
     */
    @Test
    void elConstructorFallaSiNoPuedeCrearElDirectorio() throws IOException {
        Path archivo = carpeta.resolve("no-es-directorio.txt");
        Files.writeString(archivo, "x");

        assertThrows(IOException.class, () -> new ServicioTurnos(archivo));
    }

    /**
     * Registra tres turnos para ocupar las tres ventanillas.
     *
     * @throws IOException si falla la persistencia
     */
    private void ocuparTresVentanillas() throws IOException {
        servicio.registrarTurno();
        servicio.registrarTurno();
        servicio.registrarTurno();
    }

    /**
     * Extrae los ids de una lista de turnos, conservando el orden.
     *
     * @param turnos lista de turnos
     * @return lista de ids
     */
    private static List<String> ids(List<Turno> turnos) {
        return turnos.stream().map(Turno::getId).collect(Collectors.toList());
    }
}

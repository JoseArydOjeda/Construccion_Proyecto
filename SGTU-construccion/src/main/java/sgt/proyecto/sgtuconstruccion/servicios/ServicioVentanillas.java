package sgt.proyecto.sgtuconstruccion.servicios;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sgt.proyecto.sgtuconstruccion.modelo.Turno;
import sgt.proyecto.sgtuconstruccion.modelo.Ventanilla;

/**
 * Administra el estado y la asignación manual de las ventanillas.
 *
 * <p>Mantiene tres ventanillas predefinidas (V01, V02, V03) y controla su disponibilidad.
 */
public class ServicioVentanillas {
    /** Lista interna de ventanillas administradas. */
    private final List<Ventanilla> ventanillas = new ArrayList<>();

    /**
     * Crea el servicio inicializando tres ventanillas (V01, V02, V03) en estado libre.
     */
    public ServicioVentanillas() {
        for (int i = 1; i <= 3; i++) {
            String id = String.format("V%02d", i);
            ventanillas.add(new Ventanilla(id));
        }
    }

    /**
     * Asigna un turno a la ventanilla indicada por su id (cadena).
     *
     * @param turno         turno a asignar; no puede ser {@code null}
     * @param ventanillaId  id de la ventanilla (por ejemplo {@code "V01"})
     * @throws IllegalArgumentException si {@code turno} es {@code null} o la ventanilla no existe
     * @throws IllegalStateException    si la ventanilla no está libre
     */
    public synchronized void asignar(Turno turno, String ventanillaId) {
        if (turno == null) {
            throw new IllegalArgumentException("El turno es obligatorio");
        }
        validarDisponible(ventanillaId);
        Ventanilla ventanilla = buscar(ventanillaId);
        ventanilla.setTurnoActual(turno);
        ventanilla.setEstado("OCUPADA");
    }

    /**
     * Asigna un turno a la ventanilla indicada por su número (1, 2 o 3).
     *
     * @param turno        turno a asignar; no puede ser {@code null}
     * @param ventanillaId número de la ventanilla
     * @throws IllegalArgumentException si {@code turno} es {@code null} o la ventanilla no existe
     * @throws IllegalStateException    si la ventanilla no está libre
     */
    public synchronized void asignar(Turno turno, int ventanillaId) {
        asignar(turno, String.format("V%02d", ventanillaId));
    }

    /**
     * Valida que la ventanilla indicada por número esté disponible.
     *
     * @param ventanillaId número de la ventanilla
     * @throws IllegalArgumentException si la ventanilla no existe
     * @throws IllegalStateException    si la ventanilla está ocupada
     */
    public synchronized void validarDisponible(int ventanillaId) {
        validarDisponible(String.format("V%02d", ventanillaId));
    }

    /**
     * Valida que la ventanilla indicada por id esté disponible.
     *
     * @param ventanillaId id de la ventanilla
     * @throws IllegalArgumentException si la ventanilla no existe
     * @throws IllegalStateException    si la ventanilla está ocupada
     */
    public synchronized void validarDisponible(String ventanillaId) {
        Ventanilla ventanilla = buscar(ventanillaId);
        if (ventanilla == null) {
            throw new IllegalArgumentException("No existe la ventanilla " + ventanillaId);
        }
        if (!"LIBRE".equals(ventanilla.getEstado())) {
            throw new IllegalStateException("La ventanilla " + ventanillaId + " está ocupada");
        }
    }

    /**
     * Libera la ventanilla asociada al turno indicado, si corresponde.
     *
     * @param turno turno cuya ventanilla se liberará; si es {@code null} no hace nada
     */
    public synchronized void liberar(Turno turno) {
        if (turno == null) {
            return;
        }
        String vId = turno.getVentanilla();
        if (vId == null) {
            return;
        }
        Ventanilla ventanilla = buscar(vId);
        if (ventanilla != null && ventanilla.getTurnoActual() != null
                && ventanilla.getTurnoActual().getId().equals(turno.getId())) {
            ventanilla.setTurnoActual(null);
            ventanilla.setEstado("LIBRE");
        }
    }

    /**
     * Devuelve una copia inmodificable de la lista de ventanillas.
     *
     * @return lista de ventanillas
     */
    public synchronized List<Ventanilla> consultarVentanillas() {
        return Collections.unmodifiableList(new ArrayList<>(ventanillas));
    }

    /**
     * Busca una ventanilla por su id.
     *
     * @param id id de la ventanilla
     * @return la ventanilla encontrada, o {@code null} si no existe
     */
    private Ventanilla buscar(String id) {
        for (Ventanilla ventanilla : ventanillas) {
            if (ventanilla.getId().equals(id)) {
                return ventanilla;
            }
        }
        return null;
    }
}

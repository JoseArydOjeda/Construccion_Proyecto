package sgt.proyecto.sgtuconstruccion.modelo;

/**
 * Ventanilla predefinida (V01, V02, V03) con su estado y turno en atención.
 *
 * <p>El estado es {@code "LIBRE"} cuando no hay turno asignado y {@code "OCUPADA"}
 * cuando hay un turno en atención.
 */
public class Ventanilla {

    /** Identificador de la ventanilla (por ejemplo {@code "V01"}). */
    private final String id;
    /** Estado actual de la ventanilla: {@code "LIBRE"} u {@code "OCUPADA"}. */
    private String estado;
    /** Turno actualmente en atención en esta ventanilla, o {@code null} si está libre. */
    private Turno turnoActual;

    /**
     * Crea una ventanilla con el identificador indicado, en estado {@code "LIBRE"}
     * y sin turno asignado.
     *
     * @param id identificador de la ventanilla; no puede ser nulo ni vacío
     * @throws IllegalArgumentException si {@code id} es nulo o está en blanco
     */
    public Ventanilla(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id de la ventanilla es obligatorio");
        }
        this.id = id;
        this.estado = "LIBRE";
        this.turnoActual = null;
    }

    /**
     * Devuelve el identificador de la ventanilla.
     *
     * @return el id de la ventanilla
     */
    public String getId() { return id; }

    /**
     * Devuelve el estado actual de la ventanilla.
     *
     * @return {@code "LIBRE"} u {@code "OCUPADA"}
     */
    public String getEstado() { return estado; }

    /**
     * Establece el estado de la ventanilla.
     *
     * @param estado nuevo estado ({@code "LIBRE"} u {@code "OCUPADA"})
     */
    public void setEstado(String estado) { this.estado = estado; }

    /**
     * Devuelve el turno actualmente en atención en esta ventanilla.
     *
     * @return el turno en atención, o {@code null} si la ventanilla está libre
     */
    public Turno getTurnoActual() { return turnoActual; }

    /**
     * Asigna el turno actualmente en atención en esta ventanilla.
     *
     * @param turnoActual turno a asignar, o {@code null} para liberar
     */
    public void setTurnoActual(Turno turnoActual) { this.turnoActual = turnoActual; }

    /**
     * Devuelve una representación textual de la ventanilla.
     *
     * @return cadena con el id y el estado, por ejemplo {@code "V01 (LIBRE)"}
     */
    @Override
    public String toString() {
        return id + " (" + estado + ")";
    }
}

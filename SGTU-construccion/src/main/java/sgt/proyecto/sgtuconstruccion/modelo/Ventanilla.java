package sgt.proyecto.sgtuconstruccion.modelo;

/** Ventanilla predefinida (V01, V02, V03) con su estado y turno en atención. */
public class Ventanilla {

    private final String id;
    private String estado;
    private Turno turnoActual;

    public Ventanilla(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id de la ventanilla es obligatorio");
        }
        this.id = id;
        this.estado = "LIBRE";
        this.turnoActual = null;
    }

    public String getId() { return id; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Turno getTurnoActual() { return turnoActual; }
    public void setTurnoActual(Turno turnoActual) { this.turnoActual = turnoActual; }

    @Override
    public String toString() {
        return id + " (" + estado + ")";
    }
}

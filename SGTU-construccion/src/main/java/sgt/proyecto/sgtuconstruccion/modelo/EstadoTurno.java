package sgt.proyecto.sgtuconstruccion.modelo;

/**
 * Estados posibles de un turno en el flujo de atención (ver RF-10 y RN-07 a RN-09).
 *
 * <ul>
 *   <li>{@link #EN_ESPERA}: turno registrado, aún no asignado a una ventanilla.</li>
 *   <li>{@link #EN_ATENCION}: turno asignado a una ventanilla y siendo atendido.</li>
 *   <li>{@link #ATENDIDO}: atención finalizada correctamente.</li>
 *   <li>{@link #CANCELADO}: turno cancelado antes de ser atendido.</li>
 * </ul>
 */
public enum EstadoTurno {
    /** Turno registrado, aún no asignado a una ventanilla. */
    EN_ESPERA,
    /** Turno asignado a una ventanilla y siendo atendido. */
    EN_ATENCION,
    /** Atención finalizada correctamente. */
    ATENDIDO,
    /** Turno cancelado antes de ser atendido. */
    CANCELADO
}

package sgt.proyecto.sgtuconstruccion.modelo;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Turno del sistema. Modelo mínimo pensado para la persistencia; la lógica de negocio
 * (FIFO, transiciones de estado) vive en otra capa y puede ampliar esta clase.
 *
 * <p>Es inmutable: para cambiar de estado se usa {@link #conEstado}.
 */
public final class Turno {

    /** Patrón de validación del identificador del turno. */
    private static final Pattern ID_VALIDO = Pattern.compile("[A-Za-z0-9_-]{1,20}");
    /** Patrón de validación de la ventanilla (V01, V02 o V03). */
    private static final Pattern VENTANILLA_VALIDA = Pattern.compile("V0[1-3]");

    /** Identificador único del turno. */
    private final String id;
    /** Número de secuencia del turno (orden de llegada). */
    private final long secuencia;
    /** Fecha y hora de registro del turno. */
    private final LocalDateTime fechaRegistro;
    /** Estado actual del turno. */
    private final EstadoTurno estado;
    /** Ventanilla asignada, o {@code null} si no tiene. */
    private final String ventanilla;

    /**
     * Construye un turno validando todos sus datos.
     *
     * @param id             identificador del turno (1 a 20 caracteres: letras, números, '-' o '_')
     * @param secuencia      número de secuencia positivo
     * @param fechaRegistro  fecha y hora de registro; obligatoria
     * @param estado         estado inicial del turno; obligatorio
     * @param ventanilla     {@code V01}, {@code V02} o {@code V03}; obligatoria en
     *                       {@link EstadoTurno#EN_ATENCION} y {@link EstadoTurno#ATENDIDO},
     *                       y debe ser {@code null} en {@link EstadoTurno#EN_ESPERA} y
     *                       {@link EstadoTurno#CANCELADO}
     * @throws IllegalArgumentException si algún dato es inválido o inconsistente
     */
    public Turno(String id, long secuencia, LocalDateTime fechaRegistro,
                 EstadoTurno estado, String ventanilla) {
        if (id == null || !ID_VALIDO.matcher(id).matches()) {
            throw new IllegalArgumentException(
                    "ID de turno inválido (1 a 20 caracteres: letras, números, '-' o '_'): " + id);
        }
        if (secuencia <= 0) {
            throw new IllegalArgumentException("La secuencia debe ser positiva: " + secuencia);
        }
        if (fechaRegistro == null) {
            throw new IllegalArgumentException(
                    "La fecha de registro es obligatoria (turno " + id + ")");
        }
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio (turno " + id + ")");
        }
        boolean requiereVentanilla =
                estado == EstadoTurno.EN_ATENCION || estado == EstadoTurno.ATENDIDO;
        if (requiereVentanilla && ventanilla == null) {
            throw new IllegalArgumentException(
                    "El turno " + id + " en estado " + estado + " requiere ventanilla");
        }
        if (!requiereVentanilla && ventanilla != null) {
            throw new IllegalArgumentException(
                    "El turno " + id + " en estado " + estado + " no puede tener ventanilla");
        }
        if (ventanilla != null && !VENTANILLA_VALIDA.matcher(ventanilla).matches()) {
            throw new IllegalArgumentException(
                    "Ventanilla inválida para el turno " + id + ": " + ventanilla);
        }
        this.id = id;
        this.secuencia = secuencia;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
        this.ventanilla = ventanilla;
    }

    /**
     * Devuelve una copia del turno con otro estado y ventanilla.
     *
     * @param nuevoEstado     nuevo estado del turno
     * @param nuevaVentanilla ventanilla asignada (o {@code null})
     * @return un nuevo turno con el estado y la ventanilla indicados
     */
    public Turno conEstado(EstadoTurno nuevoEstado, String nuevaVentanilla) {
        return new Turno(id, secuencia, fechaRegistro, nuevoEstado, nuevaVentanilla);
    }

    /**
     * Devuelve el identificador del turno.
     *
     * @return el id del turno
     */
    public String getId() { return id; }

    /**
     * Devuelve el número de secuencia del turno.
     *
     * @return la secuencia del turno
     */
    public long getSecuencia() { return secuencia; }

    /**
     * Devuelve la fecha y hora de registro del turno.
     *
     * @return la fecha de registro
     */
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }

    /**
     * Devuelve el estado actual del turno.
     *
     * @return el estado del turno
     */
    public EstadoTurno getEstado() { return estado; }

    /**
     * Devuelve la ventanilla asignada o {@code null} si no tiene.
     *
     * @return la ventanilla asignada o {@code null}
     */
    public String getVentanilla() { return ventanilla; }

    /**
     * Compara este turno con otro objeto por igualdad de todos sus campos.
     *
     * @param o objeto a comparar
     * @return {@code true} si son iguales
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Turno)) {
            return false;
        }
        Turno otro = (Turno) o;
        return secuencia == otro.secuencia
                && id.equals(otro.id)
                && fechaRegistro.equals(otro.fechaRegistro)
                && estado == otro.estado
                && Objects.equals(ventanilla, otro.ventanilla);
    }

    /**
     * Calcula el código hash del turno a partir de sus campos.
     *
     * @return el código hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, secuencia, fechaRegistro, estado, ventanilla);
    }

    /**
     * Devuelve una representación textual del turno.
     *
     * @return cadena con id, secuencia, fecha, estado y ventanilla
     */
    @Override
    public String toString() {
        return "Turno{" + id + ", sec=" + secuencia + ", " + fechaRegistro
                + ", " + estado + ", " + (ventanilla == null ? "-" : ventanilla) + "}";
    }
}

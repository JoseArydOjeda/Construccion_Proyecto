package sgt.proyecto.sgtuconstruccion.modelo;

import java.time.LocalDateTime;

/**
 * Registro inmutable de un error ocurrido en la aplicación, pensado para
 * retroalimentación y revisión posterior
 * (ver {@link sgt.proyecto.sgtuconstruccion.servicios.ServicioErrores}).
 */
public final class ErrorRegistrado {

    /** Fecha y hora en que se registró el error. */
    private final LocalDateTime fechaHora;
    /** Mensaje descriptivo del error. */
    private final String mensaje;
    /** Detalle adicional (por ejemplo, el mensaje de la causa), o {@code null} si no aplica. */
    private final String detalle;

    /**
     * Crea un registro de error con la fecha, mensaje y detalle indicados.
     *
     * @param fechaHora fecha y hora del error; puede ser {@code null}
     * @param mensaje   descripción del error
     * @param detalle   detalle adicional o {@code null}
     */
    public ErrorRegistrado(LocalDateTime fechaHora, String mensaje, String detalle) {
        this.fechaHora = fechaHora;
        this.mensaje = mensaje;
        this.detalle = detalle;
    }

    /**
     * Devuelve la fecha y hora en que se registró el error.
     *
     * @return la fecha y hora del error
     */
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    /**
     * Devuelve el mensaje descriptivo del error.
     *
     * @return el mensaje del error
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Devuelve el detalle adicional del error, o {@code null} si no se proporcionó.
     *
     * @return el detalle del error o {@code null}
     */
    public String getDetalle() {
        return detalle;
    }
}

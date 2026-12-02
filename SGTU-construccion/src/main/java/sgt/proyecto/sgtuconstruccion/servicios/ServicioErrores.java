package sgt.proyecto.sgtuconstruccion.servicios;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sgt.proyecto.sgtuconstruccion.modelo.ErrorRegistrado;

/**
 * Registra retroalimentación de errores para que la aplicación pueda mostrarla o revisarla.
 */
public class ServicioErrores {
    /** Lista interna de errores registrados. */
    private final List<ErrorRegistrado> errores = new ArrayList<>();

    /**
     * Registra un nuevo error con el mensaje y la causa indicados.
     *
     * @param mensaje descripción del error; no puede ser nulo ni estar en blanco
     * @param causa   excepción que originó el error, o {@code null}
     * @return el error registrado
     * @throws IllegalArgumentException si {@code mensaje} es nulo o está en blanco
     */
    public synchronized ErrorRegistrado registrarError(String mensaje, Throwable causa) {
        if (mensaje == null || mensaje.isBlank()) {
            throw new IllegalArgumentException("El mensaje del error no puede estar vacío");
        }
        String detalle = causa == null ? null : causa.getMessage();
        ErrorRegistrado error = new ErrorRegistrado(LocalDateTime.now(), mensaje, detalle);
        errores.add(error);
        return error;
    }

    /**
     * Devuelve una copia inmodificable de los errores registrados.
     *
     * @return lista de errores registrados
     */
    public synchronized List<ErrorRegistrado> consultarErrores() {
        return Collections.unmodifiableList(new ArrayList<>(errores));
    }
}

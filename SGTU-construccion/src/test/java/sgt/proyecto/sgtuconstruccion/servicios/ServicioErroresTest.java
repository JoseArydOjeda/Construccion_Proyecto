package sgt.proyecto.sgtuconstruccion.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sgt.proyecto.sgtuconstruccion.modelo.ErrorRegistrado;

/**
 * Pruebas unitarias de {@link ServicioErrores}.
 */
class ServicioErroresTest {

    /** Servicio bajo prueba. */
    private ServicioErrores servicio;

    /**
     * Crea un servicio nuevo antes de cada prueba.
     */
    @BeforeEach
    void preparar() {
        servicio = new ServicioErrores();
    }

    /**
     * Verifica que se guarden fecha, mensaje y detalle de la causa.
     */
    @Test
    void registrarErrorGuardaFechaMensajeYDetalle() {
        ErrorRegistrado error = servicio.registrarError(
                "No se pudo guardar", new RuntimeException("fallo interno"));

        assertNotNull(error.getFechaHora());
        assertEquals("No se pudo guardar", error.getMensaje());
        assertEquals("fallo interno", error.getDetalle());
    }

    /**
     * Verifica que sin causa el detalle quede nulo.
     */
    @Test
    void registrarErrorSinCausaDejaDetalleNulo() {
        ErrorRegistrado error = servicio.registrarError("Error sin causa", null);

        assertNull(error.getDetalle());
    }

    /**
     * Verifica que se rechacen mensajes nulos, vacíos o en blanco.
     */
    @Test
    void rechazaMensajeNuloOVacio() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarError(null, null));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarError("", null));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarError("   ", null));
    }

    /**
     * Verifica que varios errores se acumulen en orden de registro.
     */
    @Test
    void acumulaVariosErroresEnOrden() {
        servicio.registrarError("Primero", null);
        servicio.registrarError("Segundo", null);

        List<ErrorRegistrado> errores = servicio.consultarErrores();
        assertEquals(2, errores.size());
        assertEquals("Primero", errores.get(0).getMensaje());
        assertEquals("Segundo", errores.get(1).getMensaje());
    }

    /**
     * Verifica que la lista devuelta sea inmodificable.
     */
    @Test
    void consultarErroresEsInmodificable() {
        servicio.registrarError("Error", null);
        assertThrows(UnsupportedOperationException.class,
                () -> servicio.consultarErrores().clear());
    }

    /**
     * Verifica que la lista devuelta sea una copia y no cambie tras nuevos registros.
     */
    @Test
    void consultarErroresDevuelveUnaCopia() {
        servicio.registrarError("Primero", null);
        List<ErrorRegistrado> copia = servicio.consultarErrores();

        servicio.registrarError("Segundo", null);

        assertEquals(1, copia.size());
        assertEquals(2, servicio.consultarErrores().size());
    }
}

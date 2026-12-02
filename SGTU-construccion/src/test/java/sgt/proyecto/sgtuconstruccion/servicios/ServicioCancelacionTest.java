package sgt.proyecto.sgtuconstruccion.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sgt.proyecto.sgtuconstruccion.modelo.EstadoTurno;
import sgt.proyecto.sgtuconstruccion.modelo.Turno;

/**
 * Pruebas unitarias de {@link ServicioCancelacion}.
 */
class ServicioCancelacionTest {

    /** Directorio temporal para los archivos de datos. */
    @TempDir
    Path carpeta;

    /** Servicio de turnos usado como dependencia. */
    private ServicioTurnos servicioTurnos;

    /** Servicio bajo prueba. */
    private ServicioCancelacion servicio;

    /**
     * Prepara el servicio de turnos y el de cancelación antes de cada prueba.
     *
     * @throws IOException si no se puede preparar el directorio
     */
    @BeforeEach
    void preparar() throws IOException {
        servicioTurnos = new ServicioTurnos(carpeta);
        servicio = new ServicioCancelacion(servicioTurnos);
    }

    /**
     * Verifica que cancelar delegue en el servicio de turnos.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void cancelaUnTurnoEnEspera() throws IOException {
        servicioTurnos.registrarTurno();
        servicioTurnos.registrarTurno();
        servicioTurnos.registrarTurno();
        Turno enEspera = servicioTurnos.registrarTurno();

        servicio.cancelar(enEspera);

        assertEquals(1, servicio.consultarCancelados().size());
        assertEquals(enEspera.getId(), servicio.consultarCancelados().get(0).getId());
        assertEquals(EstadoTurno.CANCELADO, servicio.consultarCancelados().get(0).getEstado());
    }

    /**
     * Verifica que la consulta de cancelados refleje el estado del servicio de turnos.
     *
     * @throws IOException si falla la persistencia
     */
    @Test
    void consultaCanceladosDelServicioDeTurnos() throws IOException {
        assertTrue(servicio.consultarCancelados().isEmpty());

        servicioTurnos.registrarTurno();
        servicioTurnos.registrarTurno();
        servicioTurnos.registrarTurno();
        servicioTurnos.registrarTurno();
        servicioTurnos.cancelarTurnoPorId("T4");

        assertEquals(1, servicio.consultarCancelados().size());
    }

    /**
     * Verifica que el constructor rechace un servicio nulo.
     */
    @Test
    void elConstructorRechazaServicioNulo() {
        assertThrows(IllegalArgumentException.class, () -> new ServicioCancelacion(null));
    }

    /**
     * Verifica que cancelar un turno nulo lance una excepción.
     */
    @Test
    void cancelarTurnoNuloLanzaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> servicio.cancelar(null));
    }
}

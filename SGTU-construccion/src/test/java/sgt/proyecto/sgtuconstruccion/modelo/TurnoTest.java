package sgt.proyecto.sgtuconstruccion.modelo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la clase {@link Turno}.
 */
class TurnoTest {

    /** Fecha de referencia para las pruebas. */
    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 23, 18, 55);

    /**
     * Verifica que se rechace un id con coma o salto de línea.
     */
    @Test
    void rechazaIdConComaOSaltoDeLinea() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T,1", 1, FECHA, EstadoTurno.EN_ESPERA, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1\nX", 1, FECHA, EstadoTurno.EN_ESPERA, null));
    }

    /**
     * Verifica que se rechace una ventanilla inexistente.
     */
    @Test
    void rechazaVentanillaInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 1, FECHA, EstadoTurno.EN_ATENCION, "V04"));
    }

    /**
     * Verifica las reglas de ventanilla según el estado.
     */
    @Test
    void enAtencionRequiereVentanillaYEnEsperaNoPuedeTenerla() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 1, FECHA, EstadoTurno.EN_ATENCION, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 1, FECHA, EstadoTurno.EN_ESPERA, "V01"));
    }

    /**
     * Verifica que se rechace una secuencia no positiva.
     */
    @Test
    void rechazaSecuenciaNoPositiva() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 0, FECHA, EstadoTurno.EN_ESPERA, null));
    }

    /**
     * Verifica que {@link Turno#conEstado} devuelva una copia sin alterar el original.
     */
    @Test
    void conEstadoDevuelveCopiaSinAlterarElOriginal() {
        Turno espera = new Turno("T1", 1, FECHA, EstadoTurno.EN_ESPERA, null);
        Turno atencion = espera.conEstado(EstadoTurno.EN_ATENCION, "V02");
        assertEquals(EstadoTurno.EN_ESPERA, espera.getEstado());
        assertEquals(EstadoTurno.EN_ATENCION, atencion.getEstado());
        assertEquals("V02", atencion.getVentanilla());
    }

    /**
     * Verifica que se rechacen ids nulos, vacíos, en blanco o demasiado largos.
     */
    @Test
    void rechazaIdNuloVacioOEnBlanco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno(null, 1, FECHA, EstadoTurno.EN_ESPERA, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("", 1, FECHA, EstadoTurno.EN_ESPERA, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("   ", 1, FECHA, EstadoTurno.EN_ESPERA, null));
    }

    /**
     * Verifica que se rechace un id de más de 20 caracteres.
     */
    @Test
    void rechazaIdDemasiadoLargo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T123456789012345678901", 1, FECHA, EstadoTurno.EN_ESPERA, null));
    }

    /**
     * Verifica que se acepten ids con guion y guion bajo.
     */
    @Test
    void aceptaIdConGuionYGuionBajo() {
        assertDoesNotThrow(
                () -> new Turno("T-1_A", 1, FECHA, EstadoTurno.EN_ESPERA, null));
    }

    /**
     * Verifica que la fecha y el estado sean obligatorios.
     */
    @Test
    void rechazaFechaYEstadoNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 1, null, EstadoTurno.EN_ESPERA, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 1, FECHA, null, null));
    }

    /**
     * Verifica las reglas de ventanilla en los estados extremos del flujo.
     */
    @Test
    void atendidoRequiereVentanillaYCanceladoNoLaAdmite() {
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 1, FECHA, EstadoTurno.ATENDIDO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Turno("T1", 1, FECHA, EstadoTurno.CANCELADO, "V01"));
    }

    /**
     * Verifica que se acepten las tres ventanillas válidas.
     */
    @Test
    void aceptaVentanillasValidas() {
        for (String ventanilla : List.of("V01", "V02", "V03")) {
            assertDoesNotThrow(
                    () -> new Turno("T1", 1, FECHA, EstadoTurno.EN_ATENCION, ventanilla));
        }
    }

    /**
     * Verifica que {@code equals} y {@code hashCode} consideren todos los campos.
     */
    @Test
    void equalsYHashCodeUsanTodosLosCampos() {
        Turno base = new Turno("T1", 1, FECHA, EstadoTurno.EN_ESPERA, null);
        Turno igual = new Turno("T1", 1, FECHA, EstadoTurno.EN_ESPERA, null);

        assertEquals(base, igual);
        assertEquals(base.hashCode(), igual.hashCode());
        assertNotEquals(base, new Turno("T2", 1, FECHA, EstadoTurno.EN_ESPERA, null));
        assertNotEquals(base, new Turno("T1", 2, FECHA, EstadoTurno.EN_ESPERA, null));
        assertNotEquals(base,
                new Turno("T1", 1, FECHA.plusMinutes(1), EstadoTurno.EN_ESPERA, null));
        assertNotEquals(base, new Turno("T1", 1, FECHA, EstadoTurno.CANCELADO, null));
        assertNotEquals(new Turno("T1", 1, FECHA, EstadoTurno.EN_ATENCION, "V01"),
                new Turno("T1", 1, FECHA, EstadoTurno.EN_ATENCION, "V02"));
    }

    /**
     * Verifica que un turno no sea igual a {@code null} ni a otro tipo.
     */
    @Test
    void noEsIgualANuloNiAOtroTipo() {
        Turno turno = new Turno("T1", 1, FECHA, EstadoTurno.EN_ESPERA, null);

        assertNotEquals(turno, null);
        assertNotEquals(turno, "T1");
    }

    /**
     * Verifica que la representación textual incluya los campos principales.
     */
    @Test
    void toStringIncluyeLosCampos() {
        String texto = new Turno("T1", 1, FECHA, EstadoTurno.EN_ESPERA, null).toString();

        assertTrue(texto.contains("T1"));
        assertTrue(texto.contains("sec=1"));
        assertTrue(texto.contains("EN_ESPERA"));
    }
}

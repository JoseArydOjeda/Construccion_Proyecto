package sgt.proyecto.sgtuconstruccion.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sgt.proyecto.sgtuconstruccion.modelo.EstadoTurno;
import sgt.proyecto.sgtuconstruccion.modelo.Turno;
import sgt.proyecto.sgtuconstruccion.modelo.Ventanilla;

/**
 * Pruebas unitarias de {@link ServicioVentanillas}.
 */
class ServicioVentanillasTest {

    /** Fecha de referencia para las pruebas. */
    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 23, 18, 55);

    /** Servicio bajo prueba. */
    private ServicioVentanillas servicio;

    /**
     * Crea un servicio nuevo antes de cada prueba.
     */
    @BeforeEach
    void preparar() {
        servicio = new ServicioVentanillas();
    }

    /**
     * Verifica que se creen las tres ventanillas predefinidas en estado libre.
     */
    @Test
    void iniciaConTresVentanillasLibres() {
        List<Ventanilla> ventanillas = servicio.consultarVentanillas();
        assertEquals(3, ventanillas.size());
        assertEquals(List.of("V01", "V02", "V03"),
                ventanillas.stream().map(Ventanilla::getId).collect(Collectors.toList()));
        assertTrue(ventanillas.stream()
                .allMatch(v -> "LIBRE".equals(v.getEstado()) && v.getTurnoActual() == null));
    }

    /**
     * Verifica que asignar un turno ocupe la ventanilla.
     */
    @Test
    void asignarOcupaLaVentanillaConElTurno() {
        Turno turno = enAtencion("T1", 1, "V01");
        servicio.asignar(turno, "V01");

        Ventanilla ventanilla = servicio.consultarVentanillas().get(0);
        assertEquals("OCUPADA", ventanilla.getEstado());
        assertEquals(turno, ventanilla.getTurnoActual());
    }

    /**
     * Verifica que asignar por número de ventanilla use el id correcto.
     */
    @Test
    void asignarPorNumeroUsaElIdEsperado() {
        Turno turno = enAtencion("T1", 1, "V02");
        servicio.asignar(turno, 2);

        Ventanilla ventanilla = servicio.consultarVentanillas().get(1);
        assertEquals("V02", ventanilla.getId());
        assertEquals("OCUPADA", ventanilla.getEstado());
        assertEquals(turno, ventanilla.getTurnoActual());
    }

    /**
     * Verifica que no se pueda asignar una ventanilla ocupada.
     */
    @Test
    void asignarVentanillaOcupadaLanzaIllegalState() {
        servicio.asignar(enAtencion("T1", 1, "V01"), "V01");
        assertThrows(IllegalStateException.class,
                () -> servicio.asignar(enAtencion("T2", 2, "V01"), "V01"));
    }

    /**
     * Verifica que una ventanilla inexistente sea rechazada por id y por número.
     */
    @Test
    void asignarVentanillaInexistenteLanzaIllegalArgument() {
        Turno turno = enAtencion("T1", 1, "V01");
        assertThrows(IllegalArgumentException.class, () -> servicio.asignar(turno, "V04"));
        assertThrows(IllegalArgumentException.class, () -> servicio.asignar(turno, 4));
    }

    /**
     * Verifica que un turno nulo sea rechazado.
     */
    @Test
    void asignarTurnoNuloLanzaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> servicio.asignar(null, "V01"));
    }

    /**
     * Verifica la validación de disponibilidad por id y por número.
     */
    @Test
    void validaDisponibilidadPorIdYPorNumero() {
        servicio.validarDisponible("V01");
        servicio.validarDisponible(1);

        servicio.asignar(enAtencion("T1", 1, "V03"), "V03");
        assertThrows(IllegalStateException.class, () -> servicio.validarDisponible("V03"));
        assertThrows(IllegalStateException.class, () -> servicio.validarDisponible(3));
        assertThrows(IllegalArgumentException.class, () -> servicio.validarDisponible("V04"));
        assertThrows(IllegalArgumentException.class, () -> servicio.validarDisponible(4));
    }

    /**
     * Verifica que liberar solo actúe cuando el turno coincide.
     */
    @Test
    void liberarSoloActuaSiElTurnoCoincide() {
        Turno asignado = enAtencion("T1", 1, "V01");
        servicio.asignar(asignado, "V01");

        servicio.liberar(enAtencion("T2", 2, "V01"));
        Ventanilla ventanilla = servicio.consultarVentanillas().get(0);
        assertEquals("OCUPADA", ventanilla.getEstado());
        assertEquals(asignado, ventanilla.getTurnoActual());

        servicio.liberar(asignado);
        assertEquals("LIBRE", ventanilla.getEstado());
        assertNull(ventanilla.getTurnoActual());
    }

    /**
     * Verifica que liberar un turno nulo no haga nada.
     */
    @Test
    void liberarTurnoNuloNoHaceNada() {
        servicio.liberar(null);
        assertTrue(servicio.consultarVentanillas().stream()
                .allMatch(v -> "LIBRE".equals(v.getEstado())));
    }

    /**
     * Verifica que la lista de ventanillas sea inmodificable.
     */
    @Test
    void consultarVentanillasEsInmodificable() {
        assertThrows(UnsupportedOperationException.class,
                () -> servicio.consultarVentanillas().clear());
    }

    /**
     * Construye un turno en atención para la ventanilla indicada.
     *
     * @param id         id del turno
     * @param secuencia  secuencia del turno
     * @param ventanilla ventanilla asignada
     * @return el turno construido
     */
    private static Turno enAtencion(String id, long secuencia, String ventanilla) {
        return new Turno(id, secuencia, FECHA, EstadoTurno.EN_ATENCION, ventanilla);
    }
}

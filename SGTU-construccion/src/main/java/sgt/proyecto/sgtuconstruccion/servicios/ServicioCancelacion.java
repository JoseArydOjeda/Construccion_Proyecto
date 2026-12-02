package sgt.proyecto.sgtuconstruccion.servicios;

import java.io.IOException;
import java.util.List;
import sgt.proyecto.sgtuconstruccion.modelo.Turno;

/**
 * Caso de uso para cancelar turnos mediante el servicio de turnos.
 */
public class ServicioCancelacion {
    /** Servicio de turnos delegado. */
    private final ServicioTurnos servicioTurnos;

    /**
     * Crea el servicio de cancelación delegando en el servicio de turnos indicado.
     *
     * @param servicioTurnos servicio de turnos; no puede ser {@code null}
     * @throws IllegalArgumentException si {@code servicioTurnos} es {@code null}
     */
    public ServicioCancelacion(ServicioTurnos servicioTurnos) {
        if (servicioTurnos == null) {
            throw new IllegalArgumentException("El servicio de turnos es obligatorio");
        }
        this.servicioTurnos = servicioTurnos;
    }

    /**
     * Cancela el turno indicado.
     *
     * @param turno turno a cancelar
     * @throws IOException si ocurre un error de persistencia
     */
    public void cancelar(Turno turno) throws IOException {
        servicioTurnos.cancelarTurno(turno);
    }

    /**
     * Consulta la lista de turnos cancelados.
     *
     * @return lista de turnos cancelados
     */
    public List<Turno> consultarCancelados() {
        return servicioTurnos.consultarCancelados();
    }
}

package sgt.proyecto.sgtuconstruccion.servicios;

import sgt.proyecto.sgtuconstruccion.modelo.Turno;
import sgt.proyecto.sgtuconstruccion.modelo.Ventanilla;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Administra el estado y la asignación manual de las ventanillas. */
public class ServicioVentanillas {
    private final List<Ventanilla> ventanillas = new ArrayList<>();

    public ServicioVentanillas() {
        for (int i = 1; i <= 3; i++) {
            String id = String.format("V%02d", i);
            ventanillas.add(new Ventanilla(id));
        }
    }

    public synchronized void asignar(Turno turno, String ventanillaId) {
        if (turno == null) {
            throw new IllegalArgumentException("El turno es obligatorio");
        }
        validarDisponible(ventanillaId);
        Ventanilla ventanilla = buscar(ventanillaId);
        ventanilla.setTurnoActual(turno);
        ventanilla.setEstado("OCUPADA");
    }

    public synchronized void asignar(Turno turno, int ventanillaId) {
        asignar(turno, String.format("V%02d", ventanillaId));
    }

    public synchronized void validarDisponible(int ventanillaId) {
        validarDisponible(String.format("V%02d", ventanillaId));
    }

    public synchronized void validarDisponible(String ventanillaId) {
        Ventanilla ventanilla = buscar(ventanillaId);
        if (ventanilla == null) {
            throw new IllegalArgumentException("No existe la ventanilla " + ventanillaId);
        }
        if (!"LIBRE".equals(ventanilla.getEstado())) {
            throw new IllegalStateException("La ventanilla " + ventanillaId + " está ocupada");
        }
    }

    public synchronized void liberar(Turno turno) {
        if (turno == null) {
            return;
        }
        String vId = turno.getVentanilla();
        if (vId == null) return;
        Ventanilla ventanilla = buscar(vId);
        if (ventanilla != null && ventanilla.getTurnoActual() != null
                && ventanilla.getTurnoActual().getId().equals(turno.getId())) {
            ventanilla.setTurnoActual(null);
            ventanilla.setEstado("LIBRE");
        }
    }

    public synchronized List<Ventanilla> consultarVentanillas() {
        return Collections.unmodifiableList(new ArrayList<>(ventanillas));
    }

    private Ventanilla buscar(String id) {
        for (Ventanilla ventanilla : ventanillas) {
            if (ventanilla.getId().equals(id)) {
                return ventanilla;
            }
        }
        return null;
    }
}

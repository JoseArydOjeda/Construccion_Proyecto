/**
 * Módulo de la aplicación SGTU (Sistema de Gestión de Turnos).
 */
module sgt.proyecto.sgtuconstruccion {
    requires javafx.controls;
    requires javafx.fxml;

    opens sgt.proyecto.sgtuconstruccion to javafx.fxml;
    opens sgt.proyecto.sgtuconstruccion.controlador to javafx.fxml;
    opens sgt.proyecto.sgtuconstruccion.modelo to javafx.base, javafx.controls, javafx.fxml;

    exports sgt.proyecto.sgtuconstruccion;
}

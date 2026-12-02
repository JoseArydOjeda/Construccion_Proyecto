package sgt.proyecto.sgtuconstruccion;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controlador de ejemplo para la vista {@code hello-view.fxml}.
 */
public class HelloController {
    /** Etiqueta de bienvenida inyectada desde el FXML. */
    @FXML
    private Label welcomeText;

    /**
     * Maneja el clic del botón "Hello" mostrando un mensaje de bienvenida.
     */
    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}

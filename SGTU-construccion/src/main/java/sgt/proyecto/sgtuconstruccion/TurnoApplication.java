package sgt.proyecto.sgtuconstruccion;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Aplicación JavaFX principal del control de turnos.
 */
public class TurnoApplication extends Application {
    /**
     * Inicia la ventana principal cargando la vista {@code turnos-vista.fxml}.
     *
     * @param stage escenario principal
     * @throws IOException si no se puede cargar la vista
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader =
                new FXMLLoader(HelloApplication.class.getResource("turnos-vista.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1920, 1080);
        stage.setTitle("Control de turnos");
        stage.setScene(scene);
        stage.show();
    }
}

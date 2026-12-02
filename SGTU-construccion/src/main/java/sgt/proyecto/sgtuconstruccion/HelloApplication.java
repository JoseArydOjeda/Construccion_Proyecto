package sgt.proyecto.sgtuconstruccion;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Aplicación JavaFX de ejemplo ("Hello").
 */
public class HelloApplication extends Application {
    /**
     * Inicia la ventana principal cargando la vista {@code hello-view.fxml}.
     *
     * @param stage escenario principal
     * @throws IOException si no se puede cargar la vista
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader =
                new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}

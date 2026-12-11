package cl.duoc.ecoruta;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Punto de entrada de la aplicación JavaFX EcoRuta Turismo.
 */
public class App extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/cl/duoc/ecoruta/view/main-view.fxml"));
        Scene escena = new Scene(cargador.load());

        ventana.setTitle("EcoRuta Turismo - Gestión de excursiones");
        ventana.setMinWidth(960);
        ventana.setMinHeight(540);
        ventana.setScene(escena);
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
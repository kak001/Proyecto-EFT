package cl.hardsofttech;

import cl.hardsofttech.controller.PrincipalController;
import cl.hardsofttech.dao.DispositivoDAOImpl;
import cl.hardsofttech.dao.PropietarioDAOImpl;
import cl.hardsofttech.repository.DispositivoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        DispositivoRepository repository =
                new DispositivoRepository(new DispositivoDAOImpl(), new PropietarioDAOImpl());

        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/cl/hardsofttech/view/principal.fxml"));
        Parent raiz = loader.load();
        PrincipalController controlador = loader.getController();
        controlador.setRepository(repository);

        Scene escena = new Scene(raiz, 1200, 650);
        escena.getStylesheets().add(Main.class.getResource("/cl/hardsofttech/css/estilos.css").toExternalForm());

        escenario.setTitle("HardSoftTech - Gestión de órdenes de servicio");
        escenario.setMinWidth(980);
        escenario.setMinHeight(480);
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

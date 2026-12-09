package cl.artemuro;

import cl.artemuro.controller.MainController;
import cl.artemuro.dao.ClienteDAO;
import cl.artemuro.dao.DatabaseConnection;
import cl.artemuro.dao.OrdenDecoracionDAO;
import cl.artemuro.dao.impl.ClienteDAOImpl;
import cl.artemuro.dao.impl.OrdenDecoracionDAOImpl;
import cl.artemuro.model.exception.PersistenciaException;
import cl.artemuro.repository.ArteMuroRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de la aplicación de escritorio JavaFX ArteMuro.
 */
public class App extends Application {

    private static final String MAIN_FXML = "/fxml/main_view.fxml";
    private static final String STYLES_CSS = "/css/styles.css";

    @Override
    public void start(Stage primaryStage) {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            ClienteDAO clienteDAO = new ClienteDAOImpl(dbConnection);
            OrdenDecoracionDAO ordenDAO = new OrdenDecoracionDAOImpl(dbConnection);
            ArteMuroRepository repository = new ArteMuroRepository(clienteDAO, ordenDAO);

            FXMLLoader loader = new FXMLLoader(getClass().getResource(MAIN_FXML));
            Parent root = loader.load();

            MainController mainController = loader.getController();
            mainController.setRepository(repository);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource(STYLES_CSS).toExternalForm());

            primaryStage.setTitle("ArteMuro · Gestión de Decoración Mural");
            primaryStage.setMinWidth(860);
            primaryStage.setMinHeight(580);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (PersistenciaException e) {
            mostrarErrorCritico("Error de configuración de base de datos", e.getMessage());
        } catch (IOException e) {
            mostrarErrorCritico("Error de interfaz",
                    "No se pudo cargar el archivo FXML o la hoja de estilos: " + e.getMessage());
        } catch (RuntimeException e) {
            mostrarErrorCritico("Error al iniciar ArteMuro",
                    "Ocurrió un error inesperado al iniciar la aplicación: " + e.getMessage());
        }
    }

    private void mostrarErrorCritico(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (getClass().getResource(STYLES_CSS) != null) {
            alert.getDialogPane().getStylesheets().add(getClass().getResource(STYLES_CSS).toExternalForm());
        }
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

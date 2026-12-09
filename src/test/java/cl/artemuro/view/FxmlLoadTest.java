package cl.artemuro.view;

import cl.artemuro.controller.MainController;
import cl.artemuro.controller.OrdenFormController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FxmlLoadTest {

    @BeforeAll
    static void initToolkit() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    @Test
    void cargarMainViewYOrdenFormSinErrores() throws Exception {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("/fxml/main_view.fxml"));
                Parent mainRoot = mainLoader.load();
                MainController mainController = mainLoader.getController();
                assertNotNull(mainRoot);
                assertNotNull(mainController);
                Scene mainScene = new Scene(mainRoot);
                mainScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

                FXMLLoader formLoader = new FXMLLoader(getClass().getResource("/fxml/orden_form.fxml"));
                Parent formRoot = formLoader.load();
                OrdenFormController formController = formLoader.getController();
                assertNotNull(formRoot);
                assertNotNull(formController);
                Scene formScene = new Scene(formRoot);
                formScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        assertNull(error.get(), () -> "Error cargando FXML/CSS: " + error.get());
    }
}

package ticketcenter;

import java.sql.Connection;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.util.DbConnection;
import ticketcenter.view.LoginView;

/**
 * Главен клас на JavaFX приложението „Билетен център“.
 * Създава и показва основния прозорец.
 */
public class TicketCenterApp extends Application {

    private static final Logger logger = LogManager.getLogger(TicketCenterApp.class);

    /**
     * Проверява връзката с базата данни и показва основния прозорец с екрана за вход.
     *
     * @param stage основният прозорец, подаден от JavaFX
     */
    @Override
    public void start(Stage stage) {
        logger.info("Приложението е стартирано");
        try (Connection connection = DbConnection.getConnection()) {
            logger.info("Връзката с базата данни е успешна");
        } catch (Exception e) {
            logger.error("Няма връзка с базата данни: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Грешка");
            alert.setHeaderText(null);
            alert.setContentText("Няма връзка с базата данни");
            alert.showAndWait();
        }

        LoginView loginView = new LoginView(stage);
        Scene scene = loginView.createScene();
        stage.setTitle("Билетен център");
        stage.setScene(scene);
        stage.show();
    }
}

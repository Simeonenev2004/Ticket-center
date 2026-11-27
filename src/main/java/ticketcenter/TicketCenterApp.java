package ticketcenter;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Главен клас на JavaFX приложението „Билетен център“.
 * Създава и показва основния прозорец.
 */
public class TicketCenterApp extends Application {

    /**
     * Създава основния прозорец с надпис в средата и го показва.
     *
     * @param stage основният прозорец, подаден от JavaFX
     */
    @Override
    public void start(Stage stage) {
        Label label = new Label("Билетен център");
        StackPane root = new StackPane(label);
        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("Билетен център");
        stage.setScene(scene);
        stage.show();
    }
}

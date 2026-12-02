package ticketcenter.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import ticketcenter.model.User;
import ticketcenter.service.AuthService;
import ticketcenter.util.Session;

/**
 * Временен главен екран, който се показва след вход.
 */
public class MainView {

    private Stage stage;
    private AuthService authService = new AuthService();

    /**
     * Създава главния екран.
     *
     * @param stage прозорецът, в който се показва екранът
     */
    public MainView(Stage stage) {
        this.stage = stage;
    }

    /**
     * Създава сцената с поздрав към влезлия потребител и бутон за изход.
     *
     * @return готовата сцена
     */
    public Scene createScene() {
        User user = Session.getCurrentUser();
        Label welcomeLabel = new Label("Добре дошли, " + user.getFullName() + " (" + user.getRole().getDisplayName() + ")");
        welcomeLabel.setFont(Font.font(20));

        Button logoutButton = new Button("Изход");
        logoutButton.setOnAction(e -> logout());

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(welcomeLabel, logoutButton);

        return new Scene(root, 900, 600);
    }

    /**
     * Излиза от системата и връща екрана за вход.
     */
    private void logout() {
        authService.logout();
        LoginView loginView = new LoginView(stage);
        stage.setScene(loginView.createScene());
    }
}

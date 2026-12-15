package ticketcenter.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import ticketcenter.service.AuthService;

/**
 * Екран за вход в системата.
 */
public class LoginView {

    private Stage stage;
    private AuthService authService = new AuthService();
    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;

    /**
     * Създава екрана за вход.
     *
     * @param stage прозорецът, в който се показва екранът
     */
    public LoginView(Stage stage) {
        this.stage = stage;
    }

    /**
     * Създава сцената с полетата за потребителско име и парола.
     *
     * @return готовата сцена
     */
    public Scene createScene() {
        Label titleLabel = new Label("Билетен център");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));

        usernameField = new TextField();
        usernameField.setPromptText("Потребителско име");
        usernameField.setMaxWidth(260);

        passwordField = new PasswordField();
        passwordField.setPromptText("Парола");
        passwordField.setMaxWidth(260);

        Button loginButton = new Button("Вход");
        loginButton.setPrefWidth(260);

        errorLabel = new Label("");
        errorLabel.setTextFill(Color.RED);

        loginButton.setOnAction(e -> login());
        passwordField.setOnAction(e -> login());

        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(titleLabel, usernameField, passwordField, loginButton, errorLabel);

        return new Scene(root, 900, 600);
    }

    /**
     * Опитва вход с въведените данни. При успех отваря главния екран,
     * а при грешка показва съобщението в червено.
     */
    private void login() {
        try {
            authService.login(usernameField.getText(), passwordField.getText());
            MainView mainView = new MainView(stage);
            stage.setScene(mainView.createScene());
            mainView.showUnreadMessage();
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (RuntimeException ex) {
            errorLabel.setText("Няма връзка с базата данни");
        }
    }
}

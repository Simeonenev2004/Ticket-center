package ticketcenter.view;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import ticketcenter.model.Role;
import ticketcenter.model.User;
import ticketcenter.service.AuthService;
import ticketcenter.util.Session;

/**
 * Главен екран след вход: поздрав и бутон за изход горе, меню според ролята вляво
 * и избрания екран в средата.
 */
public class MainView {

    private Stage stage;
    private AuthService authService = new AuthService();
    private BorderPane root;

    /**
     * Създава главния екран.
     *
     * @param stage прозорецът, в който се показва екранът
     */
    public MainView(Stage stage) {
        this.stage = stage;
    }

    /**
     * Създава сцената с горна лента, меню вляво и съдържание в средата.
     *
     * @return готовата сцена
     */
    public Scene createScene() {
        User user = Session.getCurrentUser();

        Label welcomeLabel = new Label("Добре дошли, " + user.getFullName() + " (" + user.getRole().getDisplayName() + ")");
        welcomeLabel.setFont(Font.font(16));
        Button logoutButton = new Button("Изход");
        logoutButton.setOnAction(e -> logout());
        BorderPane top = new BorderPane();
        top.setLeft(welcomeLabel);
        top.setRight(logoutButton);
        top.setPadding(new Insets(10, 15, 10, 15));

        VBox menu = new VBox(8);
        menu.setPadding(new Insets(10));
        menu.setPrefWidth(180);
        if (user.getRole() == Role.ADMIN) {
            Button organizersButton = createMenuButton("Организатори");
            organizersButton.setOnAction(e -> showView(new OrganizersView().createView()));
            menu.getChildren().add(organizersButton);
            Button distributorsButton = createMenuButton("Разпространители");
            distributorsButton.setOnAction(e -> showView(new DistributorsView().createView()));
            menu.getChildren().add(distributorsButton);
        } else if (user.getRole() == Role.ORGANIZER) {
            Button eventsButton = createMenuButton("Моите събития");
            eventsButton.setOnAction(e -> showView(new EventsView().createView()));
            menu.getChildren().add(eventsButton);
            Button seatsButton = createMenuButton("Места и цени");
            seatsButton.setOnAction(e -> showView(new SeatsView().createView()));
            menu.getChildren().add(seatsButton);
            Button eventDistributorsButton = createMenuButton("Разпространители за събитие");
            eventDistributorsButton.setOnAction(e -> showView(new EventDistributorsView().createView()));
            menu.getChildren().add(eventDistributorsButton);
            Button profileButton = createMenuButton("Моят профил");
            profileButton.setOnAction(e -> showView(new ProfileView().createView()));
            menu.getChildren().add(profileButton);
        } else if (user.getRole() == Role.DISTRIBUTOR) {
            Button sellButton = createMenuButton("Продажба на билети");
            sellButton.setOnAction(e -> showView(new SellTicketView().createView()));
            menu.getChildren().add(sellButton);
            Button requestsButton = createMenuButton("Заявки");
            requestsButton.setOnAction(e -> showView(new RequestsView().createView()));
            menu.getChildren().add(requestsButton);
            Button profileButton = createMenuButton("Моят профил");
            profileButton.setOnAction(e -> showView(new ProfileView().createView()));
            menu.getChildren().add(profileButton);
        }

        root = new BorderPane();
        root.setTop(top);
        root.setLeft(menu);
        root.setCenter(new Label("Изберете от менюто"));

        return new Scene(root, 900, 600);
    }

    /**
     * Създава бутон за менюто, който заема цялата ширина на менюто.
     *
     * @param text текстът на бутона
     * @return готовият бутон
     */
    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    /**
     * Показва подадения екран в средата на главния екран.
     *
     * @param view екранът, който се показва
     */
    private void showView(Parent view) {
        root.setCenter(view);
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

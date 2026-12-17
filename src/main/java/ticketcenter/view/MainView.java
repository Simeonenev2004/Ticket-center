package ticketcenter.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.Role;
import ticketcenter.model.User;
import ticketcenter.service.AuthService;
import ticketcenter.service.NotificationService;
import ticketcenter.util.Session;

/**
 * Главен екран след вход: поздрав и бутон за изход горе, меню според ролята вляво
 * и избрания екран в средата.
 */
public class MainView {

    private static final Logger logger = LogManager.getLogger(MainView.class);

    private Stage stage;
    private AuthService authService = new AuthService();
    private NotificationService notificationService = new NotificationService();
    private BorderPane root;
    private Button notificationsButton;
    private Timeline timeline;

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
            Button ratingsButton = createMenuButton("Оценки");
            ratingsButton.setOnAction(e -> showView(new RatingsView().createView()));
            menu.getChildren().add(ratingsButton);
            notificationsButton = createMenuButton("Известия");
            notificationsButton.setOnAction(e -> showView(new NotificationsView(this).createView()));
            menu.getChildren().add(notificationsButton);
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
            notificationsButton = createMenuButton("Известия");
            notificationsButton.setOnAction(e -> showView(new NotificationsView(this).createView()));
            menu.getChildren().add(notificationsButton);
            Button profileButton = createMenuButton("Моят профил");
            profileButton.setOnAction(e -> showView(new ProfileView().createView()));
            menu.getChildren().add(profileButton);
        }

        root = new BorderPane();
        root.setTop(top);
        root.setLeft(menu);
        root.setCenter(new Label("Изберете от менюто"));

        if (user.getRole() == Role.ORGANIZER || user.getRole() == Role.DISTRIBUTOR) {
            refreshNotifications();
            timeline = new Timeline(new KeyFrame(Duration.minutes(5), e -> refreshNotifications()));
            timeline.setCycleCount(Timeline.INDEFINITE);
            timeline.play();
        }

        return new Scene(root, 900, 600);
    }

    /**
     * Обновява текста на бутона „Известия“ с броя на непрочетените известия.
     * За администратора няма такъв бутон и не се прави нищо.
     *
     * @throws RuntimeException при грешка с базата данни
     */
    public void updateNotificationsButton() {
        if (notificationsButton == null) {
            return;
        }
        notificationsButton.setText("Известия (" + notificationService.countMyUnread() + ")");
    }

    /**
     * Показва съобщение с броя на непрочетените известия, ако има такива.
     */
    public void showUnreadMessage() {
        if (notificationsButton == null) {
            return;
        }
        try {
            int unread = notificationService.countMyUnread();
            if (unread > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Информация");
                alert.setHeaderText(null);
                if (unread == 1) {
                    alert.setContentText("Имате 1 непрочетено известие");
                } else {
                    alert.setContentText("Имате " + unread + " непрочетени известия");
                }
                alert.showAndWait();
            }
        } catch (RuntimeException ex) {
            logger.error("Грешка при проверка на известията: " + ex.getMessage());
        }
    }

    /**
     * Създава автоматичните известия за влезлия потребител и обновява бутона „Известия“.
     * При грешка само записва в лога, за да не изскача прозорец на всеки 5 минути.
     */
    private void refreshNotifications() {
        try {
            notificationService.generateForCurrentUser();
            updateNotificationsButton();
        } catch (RuntimeException ex) {
            logger.error("Грешка при проверка на известията: " + ex.getMessage());
        }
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
        if (timeline != null) {
            timeline.stop();
        }
        authService.logout();
        LoginView loginView = new LoginView(stage);
        stage.setScene(loginView.createScene());
    }
}

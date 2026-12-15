package ticketcenter.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.Notification;
import ticketcenter.model.NotificationType;
import ticketcenter.service.NotificationService;

/**
 * Екран, в който потребителят вижда известията си и ги маркира като прочетени.
 */
public class NotificationsView {

    private MainView mainView;
    private NotificationService notificationService = new NotificationService();
    private TableView<Notification> table;

    /**
     * Създава екрана за известия.
     *
     * @param mainView главният екран, чийто бутон „Известия“ се обновява
     */
    public NotificationsView(MainView mainView) {
        this.mainView = mainView;
    }

    /**
     * Създава съдържанието на екрана: таблица с известията и бутон за маркиране като прочетени.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Известия");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        table = new TableView<>();
        TableColumn<Notification, String> dateColumn = new TableColumn<>("Дата");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        TableColumn<Notification, NotificationType> typeColumn = new TableColumn<>("Вид");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Notification, String> messageColumn = new TableColumn<>("Съобщение");
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        TableColumn<Notification, String> readColumn = new TableColumn<>("Прочетено");
        readColumn.setCellValueFactory(new PropertyValueFactory<>("readText"));
        table.getColumns().add(dateColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(messageColumn);
        table.getColumns().add(readColumn);

        Button markReadButton = new Button("Маркирай всички като прочетени");
        markReadButton.setOnAction(e -> markAllRead());

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(titleLabel, table, markReadButton);

        loadTable();
        return root;
    }

    /**
     * Зарежда известията на влезлия потребител в таблицата.
     */
    private void loadTable() {
        try {
            table.setItems(FXCollections.observableArrayList(notificationService.getMyNotifications()));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Маркира всички известия като прочетени и обновява бутона в менюто.
     */
    private void markAllRead() {
        try {
            notificationService.markAllRead();
            loadTable();
            mainView.updateNotificationsButton();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Показва съобщение за грешка.
     *
     * @param message текстът на съобщението
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Грешка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

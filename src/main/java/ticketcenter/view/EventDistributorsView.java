package ticketcenter.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.DistributionRequest;
import ticketcenter.model.Event;
import ticketcenter.model.RequestStatus;
import ticketcenter.model.User;
import ticketcenter.service.DistributionService;
import ticketcenter.service.EventService;
import ticketcenter.service.UserService;

/**
 * Екран, в който организаторът вижда заявките към разпространители за свое събитие
 * и изпраща нови заявки.
 */
public class EventDistributorsView {

    private EventService eventService = new EventService();
    private UserService userService = new UserService();
    private DistributionService distributionService = new DistributionService();
    private ComboBox<Event> eventBox;
    private ComboBox<User> distributorBox;
    private TableView<DistributionRequest> table;

    /**
     * Създава екрана за разпространители на събитие.
     */
    public EventDistributorsView() {
    }

    /**
     * Създава съдържанието на екрана: избор на събитие, таблица със заявките
     * и избор на разпространител за нова заявка.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Разпространители за събитие");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        eventBox = new ComboBox<>();
        eventBox.setPromptText("Изберете събитие");
        eventBox.setOnAction(e -> loadTable());

        table = new TableView<>();
        TableColumn<DistributionRequest, String> distributorColumn = new TableColumn<>("Разпространител");
        distributorColumn.setCellValueFactory(new PropertyValueFactory<>("distributorName"));
        TableColumn<DistributionRequest, RequestStatus> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        table.getColumns().add(distributorColumn);
        table.getColumns().add(statusColumn);

        distributorBox = new ComboBox<>();
        distributorBox.setPromptText("Изберете разпространител");
        Button sendButton = new Button("Изпрати заявка");
        sendButton.setOnAction(e -> sendRequest());
        HBox sendBox = new HBox(10);
        sendBox.getChildren().addAll(distributorBox, sendButton);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(titleLabel, eventBox, table, sendBox);

        try {
            eventBox.getItems().addAll(eventService.getMyEvents());
            distributorBox.getItems().addAll(userService.getDistributors());
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        return root;
    }

    /**
     * Зарежда заявките за избраното събитие в таблицата.
     */
    private void loadTable() {
        Event event = eventBox.getValue();
        if (event == null) {
            return;
        }
        try {
            table.setItems(FXCollections.observableArrayList(distributionService.getRequestsForEvent(event.getId())));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Изпраща заявка към избрания разпространител за избраното събитие.
     */
    private void sendRequest() {
        try {
            distributionService.sendRequest(eventBox.getValue(), distributorBox.getValue());
            loadTable();
            showInfo("Заявката е изпратена");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Показва информационно съобщение.
     *
     * @param message текстът на съобщението
     */
    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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

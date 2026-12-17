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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.DistributionRequest;
import ticketcenter.model.Event;
import ticketcenter.model.Rating;
import ticketcenter.service.EventService;
import ticketcenter.service.RatingService;

/**
 * Екран, в който организаторът оценява разпространителите с приета заявка за свое събитие
 * и вижда дадените от него оценки.
 */
public class RatingsView {

    private EventService eventService = new EventService();
    private RatingService ratingService = new RatingService();
    private ComboBox<Event> eventBox;
    private ComboBox<DistributionRequest> distributorBox;
    private ComboBox<Integer> scoreBox;
    private TextField commentField;
    private TableView<Rating> table;

    /**
     * Създава екрана за оценки.
     */
    public RatingsView() {
    }

    /**
     * Създава съдържанието на екрана: избор на събитие, разпространител и оценка,
     * поле за коментар и таблица с дадените оценки.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Оценки на разпространители");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        eventBox = new ComboBox<>();
        eventBox.setPromptText("Изберете събитие");
        eventBox.setOnAction(e -> loadDistributors());

        distributorBox = new ComboBox<>();
        distributorBox.setPromptText("Изберете разпространител");

        scoreBox = new ComboBox<>();
        scoreBox.setPromptText("Оценка");
        for (int i = 1; i <= 5; i++) {
            scoreBox.getItems().add(i);
        }

        commentField = new TextField();
        commentField.setPrefWidth(300);
        Button rateButton = new Button("Оцени");
        rateButton.setOnAction(e -> rateDistributor());
        HBox commentBox = new HBox(10);
        commentBox.getChildren().addAll(new Label("Коментар:"), commentField, rateButton);

        table = new TableView<>();
        TableColumn<Rating, String> eventColumn = new TableColumn<>("Събитие");
        eventColumn.setCellValueFactory(new PropertyValueFactory<>("eventTitle"));
        TableColumn<Rating, String> distributorColumn = new TableColumn<>("Разпространител");
        distributorColumn.setCellValueFactory(new PropertyValueFactory<>("distributorName"));
        TableColumn<Rating, Integer> scoreColumn = new TableColumn<>("Оценка");
        scoreColumn.setCellValueFactory(new PropertyValueFactory<>("score"));
        TableColumn<Rating, String> commentColumn = new TableColumn<>("Коментар");
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
        table.getColumns().add(eventColumn);
        table.getColumns().add(distributorColumn);
        table.getColumns().add(scoreColumn);
        table.getColumns().add(commentColumn);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(titleLabel, eventBox, distributorBox, scoreBox, commentBox, table);

        try {
            eventBox.getItems().addAll(eventService.getMyEvents());
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        loadTable();
        return root;
    }

    /**
     * Зарежда разпространителите с приета заявка за избраното събитие.
     */
    private void loadDistributors() {
        Event event = eventBox.getValue();
        if (event == null) {
            return;
        }
        try {
            distributorBox.setValue(null);
            distributorBox.setItems(FXCollections.observableArrayList(
                    ratingService.getAcceptedRequests(event.getId())));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Зарежда оценките, дадени от влезлия организатор, в таблицата.
     */
    private void loadTable() {
        try {
            table.setItems(FXCollections.observableArrayList(ratingService.getMyRatings()));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Записва оценка за избрания разпространител с избраната оценка и коментара.
     */
    private void rateDistributor() {
        try {
            ratingService.rateDistributor(eventBox.getValue(), distributorBox.getValue(), scoreBox.getValue(),
                    commentField.getText());
            loadTable();
            showInfo("Оценката е записана");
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

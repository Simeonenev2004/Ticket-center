package ticketcenter.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.service.EventService;

/**
 * Екран, в който организаторът добавя и редактира своите събития.
 */
public class EventsView {

    private EventService eventService = new EventService();
    private TableView<Event> table;
    private TextField titleField;
    private TextField typeField;
    private DatePicker datePicker;
    private TextField timeField;
    private TextField locationField;
    private ComboBox<EventStatus> statusBox;
    private TextField maxTicketsField;

    /**
     * Създава екрана за събития.
     */
    public EventsView() {
    }

    /**
     * Създава съдържанието на екрана: таблица със събитията и форма под нея.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Моите събития");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        table = new TableView<>();
        TableColumn<Event, String> titleColumn = new TableColumn<>("Заглавие");
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        TableColumn<Event, String> typeColumn = new TableColumn<>("Вид");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("eventType"));
        TableColumn<Event, String> dateColumn = new TableColumn<>("Дата");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        TableColumn<Event, String> locationColumn = new TableColumn<>("Място");
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        TableColumn<Event, EventStatus> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        TableColumn<Event, Integer> maxTicketsColumn = new TableColumn<>("Макс. билети");
        maxTicketsColumn.setCellValueFactory(new PropertyValueFactory<>("maxTicketsPerBuyer"));
        table.getColumns().add(titleColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(dateColumn);
        table.getColumns().add(locationColumn);
        table.getColumns().add(statusColumn);
        table.getColumns().add(maxTicketsColumn);
        table.setOnMouseClicked(e -> loadSelected());

        titleField = new TextField();
        typeField = new TextField();
        datePicker = new DatePicker();
        timeField = new TextField();
        timeField.setPromptText("19:30");
        locationField = new TextField();
        statusBox = new ComboBox<>();
        statusBox.getItems().addAll(EventStatus.values());
        maxTicketsField = new TextField();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Заглавие:"), 0, 0);
        form.add(titleField, 1, 0);
        form.add(new Label("Вид:"), 2, 0);
        form.add(typeField, 3, 0);
        form.add(new Label("Дата:"), 0, 1);
        form.add(datePicker, 1, 1);
        form.add(new Label("Час:"), 2, 1);
        form.add(timeField, 3, 1);
        form.add(new Label("Място:"), 0, 2);
        form.add(locationField, 1, 2);
        form.add(new Label("Статус:"), 2, 2);
        form.add(statusBox, 3, 2);
        form.add(new Label("Макс. билети на купувач:"), 0, 3);
        form.add(maxTicketsField, 1, 3);

        Button addButton = new Button("Добави");
        Button saveButton = new Button("Запази промените");
        Button clearButton = new Button("Изчисти");
        addButton.setOnAction(e -> addEvent());
        saveButton.setOnAction(e -> saveChanges());
        clearButton.setOnAction(e -> clearForm());
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(addButton, saveButton, clearButton);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(titleLabel, table, form, buttons);

        loadTable();
        return root;
    }

    /**
     * Зарежда събитията на влезлия организатор в таблицата.
     */
    private void loadTable() {
        try {
            table.setItems(FXCollections.observableArrayList(eventService.getMyEvents()));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Зарежда избраното в таблицата събитие във формата.
     */
    private void loadSelected() {
        Event selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        titleField.setText(selected.getTitle());
        typeField.setText(selected.getEventType());
        datePicker.setValue(selected.getEventDate().toLocalDate());
        timeField.setText(selected.getEventDate().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        locationField.setText(selected.getLocation());
        statusBox.setValue(selected.getStatus());
        maxTicketsField.setText(String.valueOf(selected.getMaxTicketsPerBuyer()));
    }

    /**
     * Добавя ново събитие с данните от формата.
     */
    private void addEvent() {
        try {
            LocalDateTime eventDate = readDateTime();
            int maxTickets = readMaxTickets();
            eventService.createEvent(titleField.getText(), typeField.getText(), eventDate, locationField.getText(),
                    statusBox.getValue(), maxTickets);
            loadTable();
            clearForm();
            showInfo("Събитието е добавено");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Запазва промените по избраното в таблицата събитие.
     */
    private void saveChanges() {
        Event selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Внимание");
            alert.setHeaderText(null);
            alert.setContentText("Изберете събитие от таблицата");
            alert.showAndWait();
            return;
        }
        try {
            LocalDateTime eventDate = readDateTime();
            int maxTickets = readMaxTickets();
            eventService.updateEvent(selected, titleField.getText(), typeField.getText(), eventDate,
                    locationField.getText(), statusBox.getValue(), maxTickets);
            loadTable();
            showInfo("Промените са запазени");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Изчиства формата и маха избора в таблицата.
     */
    private void clearForm() {
        titleField.setText("");
        typeField.setText("");
        datePicker.setValue(null);
        timeField.setText("");
        locationField.setText("");
        statusBox.setValue(null);
        maxTicketsField.setText("");
        table.getSelectionModel().clearSelection();
    }

    /**
     * Прочита датата и часа от формата.
     *
     * @return датата и часът на събитието
     * @throws IllegalArgumentException ако няма избрана дата или часът не е във формат ЧЧ:ММ
     */
    private LocalDateTime readDateTime() {
        LocalDate date = datePicker.getValue();
        if (date == null) {
            throw new IllegalArgumentException("Въведете дата и час във формат ЧЧ:ММ");
        }
        try {
            LocalTime time = LocalTime.parse(timeField.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            return LocalDateTime.of(date, time);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Въведете дата и час във формат ЧЧ:ММ");
        }
    }

    /**
     * Прочита ограничението за брой билети от формата.
     *
     * @return най-многото билети за един купувач
     * @throws IllegalArgumentException ако въведеното не е цяло число
     */
    private int readMaxTickets() {
        try {
            return Integer.parseInt(maxTicketsField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ограничението трябва да е цяло число");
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

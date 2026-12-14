package ticketcenter.view;

import java.util.List;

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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.Event;
import ticketcenter.model.SeatCategory;
import ticketcenter.service.EventService;

/**
 * Екран, в който организаторът задава видовете места, броя им и цените за свое събитие.
 */
public class SeatsView {

    private EventService eventService = new EventService();
    private ComboBox<Event> eventBox;
    private Label totalLabel;
    private TableView<SeatCategory> table;
    private TextField nameField;
    private TextField seatCountField;
    private TextField priceField;

    /**
     * Създава екрана за места и цени.
     */
    public SeatsView() {
    }

    /**
     * Създава съдържанието на екрана: избор на събитие, общ брой места,
     * таблица с видовете места и форма под нея.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Места и цени");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        eventBox = new ComboBox<>();
        eventBox.setPromptText("Изберете събитие");
        eventBox.setOnAction(e -> loadTable());

        totalLabel = new Label("Общо места: 0");

        table = new TableView<>();
        TableColumn<SeatCategory, String> nameColumn = new TableColumn<>("Вид");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<SeatCategory, Integer> seatCountColumn = new TableColumn<>("Брой места");
        seatCountColumn.setCellValueFactory(new PropertyValueFactory<>("seatCount"));
        TableColumn<SeatCategory, String> priceColumn = new TableColumn<>("Цена (€)");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("formattedPrice"));
        table.getColumns().add(nameColumn);
        table.getColumns().add(seatCountColumn);
        table.getColumns().add(priceColumn);
        table.setOnMouseClicked(e -> loadSelected());

        nameField = new TextField();
        seatCountField = new TextField();
        priceField = new TextField();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Вид:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Брой места:"), 0, 1);
        form.add(seatCountField, 1, 1);
        form.add(new Label("Цена (€):"), 0, 2);
        form.add(priceField, 1, 2);

        Button addButton = new Button("Добави");
        Button saveButton = new Button("Запази промените");
        Button deleteButton = new Button("Изтрий");
        Button clearButton = new Button("Изчисти");
        addButton.setOnAction(e -> addCategory());
        saveButton.setOnAction(e -> saveChanges());
        deleteButton.setOnAction(e -> deleteCategory());
        clearButton.setOnAction(e -> clearForm());
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(addButton, saveButton, deleteButton, clearButton);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(titleLabel, eventBox, totalLabel, table, form, buttons);

        try {
            eventBox.getItems().addAll(eventService.getMyEvents());
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        return root;
    }

    /**
     * Зарежда видовете места на избраното събитие в таблицата и обновява общия брой места.
     */
    private void loadTable() {
        Event event = eventBox.getValue();
        if (event == null) {
            return;
        }
        try {
            List<SeatCategory> categories = eventService.getSeatCategories(event.getId());
            table.setItems(FXCollections.observableArrayList(categories));
            int total = 0;
            for (int i = 0; i < categories.size(); i++) {
                total = total + categories.get(i).getSeatCount();
            }
            totalLabel.setText("Общо места: " + total);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Зарежда избрания в таблицата вид места във формата.
     */
    private void loadSelected() {
        SeatCategory selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        nameField.setText(selected.getName());
        seatCountField.setText(String.valueOf(selected.getSeatCount()));
        priceField.setText(String.valueOf(selected.getPrice()));
    }

    /**
     * Добавя нов вид места към избраното събитие с данните от формата.
     */
    private void addCategory() {
        try {
            int seatCount = readSeatCount();
            double price = readPrice();
            eventService.addSeatCategory(eventBox.getValue(), nameField.getText(), seatCount, price);
            loadTable();
            clearForm();
            showInfo("Видът места е добавен");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Запазва промените по избрания в таблицата вид места.
     */
    private void saveChanges() {
        try {
            int seatCount = readSeatCount();
            double price = readPrice();
            eventService.updateSeatCategory(table.getSelectionModel().getSelectedItem(), nameField.getText(),
                    seatCount, price);
            loadTable();
            showInfo("Промените са запазени");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Изтрива избрания в таблицата вид места.
     */
    private void deleteCategory() {
        try {
            eventService.deleteSeatCategory(table.getSelectionModel().getSelectedItem());
            loadTable();
            clearForm();
            showInfo("Видът места е изтрит");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Изчиства формата и маха избора в таблицата.
     */
    private void clearForm() {
        nameField.setText("");
        seatCountField.setText("");
        priceField.setText("");
        table.getSelectionModel().clearSelection();
    }

    /**
     * Прочита броя места от формата.
     *
     * @return броят места
     * @throws IllegalArgumentException ако въведеното не е цяло число
     */
    private int readSeatCount() {
        try {
            return Integer.parseInt(seatCountField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Броят места трябва да е цяло число");
        }
    }

    /**
     * Прочита цената от формата. Приема и запетая вместо точка.
     *
     * @return цената
     * @throws IllegalArgumentException ако въведеното не е число
     */
    private double readPrice() {
        try {
            return Double.parseDouble(priceField.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Цената трябва да е число");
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

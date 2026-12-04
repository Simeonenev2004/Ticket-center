package ticketcenter.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.Organizer;
import ticketcenter.model.User;
import ticketcenter.service.UserService;

/**
 * Екран, в който администраторът добавя организатори и редактира профилите им.
 */
public class OrganizersView {

    private UserService userService = new UserService();
    private TableView<User> table;
    private TextField usernameField;
    private PasswordField passwordField;
    private TextField fullNameField;
    private TextField phoneField;
    private TextField emailField;

    /**
     * Създава екрана за организатори.
     */
    public OrganizersView() {
    }

    /**
     * Създава съдържанието на екрана: таблица с организаторите и форма под нея.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Организатори");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        table = new TableView<User>();
        TableColumn<User, String> usernameColumn = new TableColumn<User, String>("Потребител");
        usernameColumn.setCellValueFactory(new PropertyValueFactory<User, String>("username"));
        TableColumn<User, String> fullNameColumn = new TableColumn<User, String>("Име");
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<User, String>("fullName"));
        TableColumn<User, String> phoneColumn = new TableColumn<User, String>("Телефон");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<User, String>("phone"));
        TableColumn<User, String> emailColumn = new TableColumn<User, String>("Имейл");
        emailColumn.setCellValueFactory(new PropertyValueFactory<User, String>("email"));
        table.getColumns().add(usernameColumn);
        table.getColumns().add(fullNameColumn);
        table.getColumns().add(phoneColumn);
        table.getColumns().add(emailColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setOnMouseClicked(e -> loadSelected());

        usernameField = new TextField();
        passwordField = new PasswordField();
        fullNameField = new TextField();
        phoneField = new TextField();
        emailField = new TextField();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Потребителско име:"), 0, 0);
        form.add(usernameField, 1, 0);
        form.add(new Label("Парола:"), 2, 0);
        form.add(passwordField, 3, 0);
        form.add(new Label("Име:"), 0, 1);
        form.add(fullNameField, 1, 1);
        form.add(new Label("Телефон:"), 2, 1);
        form.add(phoneField, 3, 1);
        form.add(new Label("Имейл:"), 0, 2);
        form.add(emailField, 1, 2);

        Button addButton = new Button("Добави");
        Button saveButton = new Button("Запази промените");
        Button clearButton = new Button("Изчисти");
        addButton.setOnAction(e -> addOrganizer());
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
     * Зарежда организаторите от базата в таблицата.
     */
    private void loadTable() {
        try {
            table.setItems(FXCollections.observableArrayList(userService.getOrganizers()));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Зарежда избрания в таблицата организатор във формата
     * и прави неактивни полетата за потребителско име и парола.
     */
    private void loadSelected() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        usernameField.setText(selected.getUsername());
        passwordField.setText("");
        fullNameField.setText(selected.getFullName());
        phoneField.setText(selected.getPhone());
        emailField.setText(selected.getEmail());
        usernameField.setDisable(true);
        passwordField.setDisable(true);
    }

    /**
     * Добавя нов организатор с данните от формата.
     */
    private void addOrganizer() {
        try {
            userService.createOrganizer(usernameField.getText(), passwordField.getText(), fullNameField.getText(),
                    phoneField.getText(), emailField.getText());
            loadTable();
            clearForm();
            showInfo("Организаторът е добавен");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Запазва промените по избрания в таблицата организатор.
     */
    private void saveChanges() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Внимание");
            alert.setHeaderText(null);
            alert.setContentText("Изберете организатор от таблицата");
            alert.showAndWait();
            return;
        }
        try {
            userService.updateOrganizer((Organizer) selected, fullNameField.getText(), phoneField.getText(),
                    emailField.getText());
            loadTable();
            showInfo("Промените са запазени");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Изчиства формата, маха избора в таблицата и активира отново
     * полетата за потребителско име и парола.
     */
    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        fullNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        table.getSelectionModel().clearSelection();
        usernameField.setDisable(false);
        passwordField.setDisable(false);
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

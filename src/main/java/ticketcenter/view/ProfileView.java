package ticketcenter.view;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.Distributor;
import ticketcenter.model.Role;
import ticketcenter.model.User;
import ticketcenter.service.RatingService;
import ticketcenter.service.UserService;
import ticketcenter.util.Session;

/**
 * Екран, в който организаторът или разпространителят вижда и редактира своя профил
 * и сменя паролата си.
 */
public class ProfileView {

    private UserService userService = new UserService();
    private RatingService ratingService = new RatingService();
    private TextField fullNameField;
    private TextField phoneField;
    private TextField emailField;
    private PasswordField oldPasswordField;
    private PasswordField newPasswordField;
    private PasswordField confirmPasswordField;

    /**
     * Създава екрана за профил.
     */
    public ProfileView() {
    }

    /**
     * Създава съдържанието на екрана: данни само за четене, форма за данните
     * и форма за смяна на паролата.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        User user = Session.getCurrentUser();

        Label titleLabel = new Label("Моят профил");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        VBox info = new VBox(5);
        info.getChildren().add(new Label("Потребителско име: " + user.getUsername()));
        info.getChildren().add(new Label("Роля: " + user.getRole().getDisplayName()));
        if (user.getRole() == Role.DISTRIBUTOR) {
            Distributor distributor = (Distributor) user;
            info.getChildren().add(new Label("Хонорар: " + distributor.getFeePercent() + " %"));
            try {
                int count = ratingService.countRatings(user.getId());
                if (count > 0) {
                    double average = ratingService.getAverageRating(user.getId());
                    info.getChildren().add(new Label("Рейтинг: " + String.format("%.1f", average) + " от 5 ("
                            + count + " оценки)"));
                } else {
                    info.getChildren().add(new Label("Рейтинг: все още няма оценки"));
                }
            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }
        }

        Label dataLabel = new Label("Данни");
        dataLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        fullNameField = new TextField(user.getFullName());
        phoneField = new TextField(user.getPhone());
        emailField = new TextField(user.getEmail());
        GridPane dataForm = new GridPane();
        dataForm.setHgap(10);
        dataForm.setVgap(8);
        dataForm.add(new Label("Име:"), 0, 0);
        dataForm.add(fullNameField, 1, 0);
        dataForm.add(new Label("Телефон:"), 0, 1);
        dataForm.add(phoneField, 1, 1);
        dataForm.add(new Label("Имейл:"), 0, 2);
        dataForm.add(emailField, 1, 2);
        Button saveButton = new Button("Запази");
        saveButton.setOnAction(e -> saveProfile());

        Label passwordLabel = new Label("Смяна на парола");
        passwordLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        oldPasswordField = new PasswordField();
        newPasswordField = new PasswordField();
        confirmPasswordField = new PasswordField();
        GridPane passwordForm = new GridPane();
        passwordForm.setHgap(10);
        passwordForm.setVgap(8);
        passwordForm.add(new Label("Стара парола:"), 0, 0);
        passwordForm.add(oldPasswordField, 1, 0);
        passwordForm.add(new Label("Нова парола:"), 0, 1);
        passwordForm.add(newPasswordField, 1, 1);
        passwordForm.add(new Label("Повтори новата парола:"), 0, 2);
        passwordForm.add(confirmPasswordField, 1, 2);
        Button changePasswordButton = new Button("Смени паролата");
        changePasswordButton.setOnAction(e -> changePassword());

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(titleLabel, info, dataLabel, dataForm, saveButton,
                passwordLabel, passwordForm, changePasswordButton);
        return root;
    }

    /**
     * Запазва промените по името, телефона и имейла.
     */
    private void saveProfile() {
        try {
            userService.updateOwnProfile(Session.getCurrentUser(), fullNameField.getText(), phoneField.getText(),
                    emailField.getText());
            showInfo("Профилът е обновен");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Сменя паролата и при успех изчиства трите полета за парола.
     */
    private void changePassword() {
        try {
            userService.changePassword(Session.getCurrentUser(), oldPasswordField.getText(),
                    newPasswordField.getText(), confirmPasswordField.getText());
            oldPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
            showInfo("Паролата е сменена");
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

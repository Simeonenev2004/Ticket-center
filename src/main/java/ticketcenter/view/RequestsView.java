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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.DistributionRequest;
import ticketcenter.model.RequestStatus;
import ticketcenter.service.DistributionService;

/**
 * Екран, в който разпространителят вижда заявките към него и ги приема или отказва.
 */
public class RequestsView {

    private DistributionService distributionService = new DistributionService();
    private TableView<DistributionRequest> table;

    /**
     * Създава екрана за заявки.
     */
    public RequestsView() {
    }

    /**
     * Създава съдържанието на екрана: таблица със заявките и бутони за приемане и отказ.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Заявки");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        table = new TableView<>();
        TableColumn<DistributionRequest, String> eventColumn = new TableColumn<>("Събитие");
        eventColumn.setCellValueFactory(new PropertyValueFactory<>("eventTitle"));
        TableColumn<DistributionRequest, String> organizerColumn = new TableColumn<>("Организатор");
        organizerColumn.setCellValueFactory(new PropertyValueFactory<>("organizerName"));
        TableColumn<DistributionRequest, RequestStatus> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        table.getColumns().add(eventColumn);
        table.getColumns().add(organizerColumn);
        table.getColumns().add(statusColumn);

        Button acceptButton = new Button("Приеми");
        Button rejectButton = new Button("Откажи");
        acceptButton.setOnAction(e -> acceptRequest());
        rejectButton.setOnAction(e -> rejectRequest());
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(acceptButton, rejectButton);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(titleLabel, table, buttons);

        loadTable();
        return root;
    }

    /**
     * Зарежда заявките към влезлия разпространител в таблицата.
     */
    private void loadTable() {
        try {
            table.setItems(FXCollections.observableArrayList(distributionService.getMyRequests()));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Приема избраната в таблицата заявка.
     */
    private void acceptRequest() {
        try {
            distributionService.acceptRequest(table.getSelectionModel().getSelectedItem());
            loadTable();
            showInfo("Заявката е приета");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Отказва избраната в таблицата заявка.
     */
    private void rejectRequest() {
        try {
            distributionService.rejectRequest(table.getSelectionModel().getSelectedItem());
            loadTable();
            showInfo("Заявката е отказана");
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

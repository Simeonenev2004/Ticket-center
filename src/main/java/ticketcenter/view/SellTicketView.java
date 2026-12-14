package ticketcenter.view;

import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import ticketcenter.model.Event;
import ticketcenter.model.SeatCategory;
import ticketcenter.model.Ticket;
import ticketcenter.service.TicketService;

/**
 * Екран, в който разпространителят продава билети за събитията, за които е приел заявка.
 */
public class SellTicketView {

    private TicketService ticketService = new TicketService();
    private ComboBox<Event> eventBox;
    private Label limitLabel;
    private ComboBox<SeatCategory> categoryBox;
    private Label freeSeatsLabel;
    private ComboBox<Integer> seatBox;
    private TextField buyerNameField;
    private TextField buyerPhoneField;
    private TextField buyerEmailField;

    /**
     * Създава екрана за продажба на билети.
     */
    public SellTicketView() {
    }

    /**
     * Създава съдържанието на екрана: избор на събитие, вид места и място
     * и форма с данните на купувача.
     *
     * @return готовото съдържание
     */
    public Parent createView() {
        Label titleLabel = new Label("Продажба на билети");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().add(titleLabel);

        List<Event> events;
        try {
            events = ticketService.getEventsForSale();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
            return root;
        }
        if (events.isEmpty()) {
            root.getChildren().add(new Label("Няма събития, за които можете да продавате"));
            return root;
        }

        eventBox = new ComboBox<>();
        eventBox.setPromptText("Изберете събитие");
        eventBox.getItems().addAll(events);
        eventBox.setOnAction(e -> loadCategories());
        limitLabel = new Label("");

        categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Изберете вид места");
        categoryBox.setOnAction(e -> loadFreeSeats());
        freeSeatsLabel = new Label("");

        seatBox = new ComboBox<>();
        seatBox.setPromptText("Изберете място");

        buyerNameField = new TextField();
        buyerPhoneField = new TextField();
        buyerEmailField = new TextField();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Име на купувача:"), 0, 0);
        form.add(buyerNameField, 1, 0);
        form.add(new Label("Телефон:"), 0, 1);
        form.add(buyerPhoneField, 1, 1);
        form.add(new Label("Имейл:"), 0, 2);
        form.add(buyerEmailField, 1, 2);

        Button sellButton = new Button("Продай");
        sellButton.setOnAction(e -> sellTicket());

        root.getChildren().addAll(eventBox, limitLabel, categoryBox, freeSeatsLabel, seatBox, form, sellButton);
        return root;
    }

    /**
     * Зарежда видовете места на избраното събитие, показва ограничението
     * за билети на купувач и изчиства избора на място.
     */
    private void loadCategories() {
        Event event = eventBox.getValue();
        if (event == null) {
            return;
        }
        try {
            categoryBox.setValue(null);
            categoryBox.setItems(FXCollections.observableArrayList(ticketService.getSeatCategories(event.getId())));
            limitLabel.setText("Ограничение: " + event.getMaxTicketsPerBuyer() + " билета на купувач");
            seatBox.setValue(null);
            seatBox.getItems().clear();
            freeSeatsLabel.setText("");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Зарежда свободните места за избрания вид места и показва броя им.
     */
    private void loadFreeSeats() {
        SeatCategory category = categoryBox.getValue();
        if (category == null) {
            return;
        }
        try {
            List<Integer> freeSeats = ticketService.getFreeSeats(category);
            seatBox.setValue(null);
            seatBox.setItems(FXCollections.observableArrayList(freeSeats));
            freeSeatsLabel.setText("Свободни места: " + freeSeats.size());
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Продава билет за избраното място с данните на купувача от формата.
     */
    private void sellTicket() {
        try {
            Event event = eventBox.getValue();
            SeatCategory category = categoryBox.getValue();
            Ticket ticket = ticketService.sellTicket(event, category, seatBox.getValue(), buyerNameField.getText(),
                    buyerPhoneField.getText(), buyerEmailField.getText());
            loadFreeSeats();
            buyerNameField.setText("");
            buyerPhoneField.setText("");
            buyerEmailField.setText("");
            showInfo("Билетът е продаден: " + event.getTitle() + ", " + category.getName() + ", място "
                    + ticket.getSeatNumber() + ", " + category.getFormattedPrice() + " €");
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

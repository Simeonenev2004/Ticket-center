package ticketcenter;

/**
 * Входна точка на приложението „Билетен център“.
 * Единствената задача на класа е да стартира JavaFX приложението.
 */
public class Main {

    /**
     * Стартира JavaFX приложението.
     *
     * @param args аргументи от командния ред
     */
    public static void main(String... args) {
        TicketCenterApp.launch(TicketCenterApp.class, args);
    }
}

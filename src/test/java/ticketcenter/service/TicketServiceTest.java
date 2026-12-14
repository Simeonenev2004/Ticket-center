package ticketcenter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.model.SeatCategory;

/**
 * Тестове за проверките в {@link TicketService}, които се правят преди достъп до базата.
 */
public class TicketServiceTest {

    private TicketService ticketService = new TicketService();
    private SeatCategory category = new SeatCategory(4, 2, "Партер", 150, 35.0);

    /**
     * Създава събитие за тестовете.
     *
     * @param eventDate дата и час на събитието
     * @param status    състояние на събитието
     * @return тестовото събитие
     */
    private Event createEvent(LocalDateTime eventDate, EventStatus status) {
        return new Event(2, 2, "Хамлет", "Театър", eventDate, "София", status, 6);
    }

    /**
     * Проверява, че продажба без избрано място не се приема.
     */
    @Test
    public void sellTicketWithoutSeatThrows() {
        Event event = createEvent(LocalDateTime.now().plusDays(2), EventStatus.ON_SALE);
        try {
            ticketService.sellTicket(event, category, null, "Иван Иванов", "0888123456", "");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Изберете събитие, вид места и място", e.getMessage());
        }
    }

    /**
     * Проверява, че продажба без телефон на купувача не се приема.
     */
    @Test
    public void sellTicketWithEmptyPhoneThrows() {
        Event event = createEvent(LocalDateTime.now().plusDays(2), EventStatus.ON_SALE);
        try {
            ticketService.sellTicket(event, category, 20, "Иван Иванов", "", "");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Попълнете име и телефон на купувача", e.getMessage());
        }
    }

    /**
     * Проверява, че не се продават билети за събитие, което не е в продажба.
     */
    @Test
    public void sellTicketForPlannedEventThrows() {
        Event event = createEvent(LocalDateTime.now().plusDays(2), EventStatus.PLANNED);
        try {
            ticketService.sellTicket(event, category, 20, "Иван Иванов", "0888123456", "");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Събитието не е в продажба", e.getMessage());
        }
    }

    /**
     * Проверява, че не се продават билети за събитие с минала дата.
     */
    @Test
    public void sellTicketForPastEventThrows() {
        Event event = createEvent(LocalDateTime.now().minusDays(1), EventStatus.ON_SALE);
        try {
            ticketService.sellTicket(event, category, 20, "Иван Иванов", "0888123456", "");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Събитието вече е минало", e.getMessage());
        }
    }
}

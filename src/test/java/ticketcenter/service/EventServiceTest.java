package ticketcenter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;

/**
 * Тестове за проверките в {@link EventService}, които се правят преди достъп до базата,
 * и за форматирането на датата на събитие.
 */
public class EventServiceTest {

    private EventService eventService = new EventService();

    /**
     * Проверява, че събитие с празно заглавие не се приема.
     */
    @Test
    public void createEventWithEmptyTitleThrows() {
        try {
            eventService.createEvent("", "Концерт", LocalDateTime.now().plusDays(10), "София",
                    EventStatus.PLANNED, 4);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Попълнете заглавие, вид и място", e.getMessage());
        }
    }

    /**
     * Проверява, че ново събитие с дата в миналото не се приема.
     */
    @Test
    public void createEventWithPastDateThrows() {
        try {
            eventService.createEvent("Концерт", "Концерт", LocalDateTime.now().minusDays(1), "София",
                    EventStatus.PLANNED, 4);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Датата трябва да е в бъдещето", e.getMessage());
        }
    }

    /**
     * Проверява, че ограничение 0 билета не се приема.
     */
    @Test
    public void createEventWithZeroMaxTicketsThrows() {
        try {
            eventService.createEvent("Концерт", "Концерт", LocalDateTime.now().plusDays(10), "София",
                    EventStatus.PLANNED, 0);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Ограничението трябва да е поне 1 билет", e.getMessage());
        }
    }

    /**
     * Проверява, че датата на събитие се показва във формат dd.MM.yyyy HH:mm.
     */
    @Test
    public void formattedDateUsesDayMonthYearHourMinute() {
        Event event = new Event(0, 2, "Концерт", "Концерт", LocalDateTime.of(2026, 12, 24, 19, 30), "София",
                EventStatus.PLANNED, 4);
        assertEquals("24.12.2026 19:30", event.getFormattedDate());
    }

    /**
     * Проверява, че вид места без избрано събитие не се приема.
     */
    @Test
    public void addSeatCategoryWithoutEventThrows() {
        try {
            eventService.addSeatCategory(null, "Ложа", 10, 45.5);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Изберете събитие", e.getMessage());
        }
    }

    /**
     * Проверява, че вид места с 0 места не се приема.
     */
    @Test
    public void addSeatCategoryWithZeroSeatsThrows() {
        Event event = new Event(2, 2, "Хамлет", "Театър", LocalDateTime.now().plusDays(2), "София",
                EventStatus.ON_SALE, 6);
        try {
            eventService.addSeatCategory(event, "Ложа", 0, 45.5);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Броят места трябва да е поне 1", e.getMessage());
        }
    }

    /**
     * Проверява, че вид места с отрицателна цена не се приема.
     */
    @Test
    public void addSeatCategoryWithNegativePriceThrows() {
        Event event = new Event(2, 2, "Хамлет", "Театър", LocalDateTime.now().plusDays(2), "София",
                EventStatus.ON_SALE, 6);
        try {
            eventService.addSeatCategory(event, "Ложа", 10, -5);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Цената не може да е отрицателна", e.getMessage());
        }
    }
}

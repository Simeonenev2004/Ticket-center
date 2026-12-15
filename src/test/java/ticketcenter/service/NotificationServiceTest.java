package ticketcenter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;

/**
 * Тестове за проверката в {@link NotificationService} дали събитие наближава с непродадени места.
 */
public class NotificationServiceTest {

    private NotificationService notificationService = new NotificationService();
    private LocalDate today = LocalDate.of(2026, 12, 15);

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
     * Проверява, че събитие след 2 дни със свободни места е наближаващо.
     */
    @Test
    public void eventInTwoDaysWithFreeSeatsIsUpcoming() {
        Event event = createEvent(LocalDateTime.of(2026, 12, 17, 19, 0), EventStatus.ON_SALE);
        assertEquals(true, notificationService.isUpcomingWithUnsold(event, 3, 230, today));
    }

    /**
     * Проверява, че събитие след 5 дни не е наближаващо.
     */
    @Test
    public void eventInFiveDaysIsNotUpcoming() {
        Event event = createEvent(LocalDateTime.of(2026, 12, 20, 19, 0), EventStatus.ON_SALE);
        assertEquals(false, notificationService.isUpcomingWithUnsold(event, 3, 230, today));
    }

    /**
     * Проверява, че събитие след 2 дни без свободни места не е наближаващо с непродадени места.
     */
    @Test
    public void soldOutEventIsNotUpcoming() {
        Event event = createEvent(LocalDateTime.of(2026, 12, 17, 19, 0), EventStatus.ON_SALE);
        assertEquals(false, notificationService.isUpcomingWithUnsold(event, 230, 230, today));
    }

    /**
     * Проверява, че събитие в миналото не е наближаващо.
     */
    @Test
    public void pastEventIsNotUpcoming() {
        Event event = createEvent(LocalDateTime.of(2026, 12, 10, 19, 0), EventStatus.ON_SALE);
        assertEquals(false, notificationService.isUpcomingWithUnsold(event, 3, 230, today));
    }

    /**
     * Проверява, че събитие след 2 дни, което не е в продажба, не е наближаващо.
     */
    @Test
    public void plannedEventIsNotUpcoming() {
        Event event = createEvent(LocalDateTime.of(2026, 12, 17, 19, 0), EventStatus.PLANNED);
        assertEquals(false, notificationService.isUpcomingWithUnsold(event, 3, 230, today));
    }
}

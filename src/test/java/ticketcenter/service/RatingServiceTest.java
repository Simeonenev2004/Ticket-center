package ticketcenter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ticketcenter.model.DistributionRequest;
import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.model.RequestStatus;

/**
 * Тестове за проверките в {@link RatingService}, които се правят преди достъп до базата.
 */
public class RatingServiceTest {

    private RatingService ratingService = new RatingService();
    private Event event = new Event(2, 2, "Хамлет", "Театър", LocalDateTime.now().plusDays(2), "София",
            EventStatus.ON_SALE, 6);

    /**
     * Проверява, че оценка без избрано събитие не се приема.
     */
    @Test
    public void rateWithoutEventThrows() {
        DistributionRequest request = new DistributionRequest(3, 2, 4, RequestStatus.ACCEPTED, LocalDateTime.now());
        try {
            ratingService.rateDistributor(null, request, 5, "");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Изберете събитие и разпространител", e.getMessage());
        }
    }

    /**
     * Проверява, че без избрана оценка не се записва нищо.
     */
    @Test
    public void rateWithoutScoreThrows() {
        DistributionRequest request = new DistributionRequest(3, 2, 4, RequestStatus.ACCEPTED, LocalDateTime.now());
        try {
            ratingService.rateDistributor(event, request, null, "");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Изберете оценка", e.getMessage());
        }
    }

    /**
     * Проверява, че разпространител с чакаща заявка не може да се оценява.
     */
    @Test
    public void ratePendingRequestThrows() {
        DistributionRequest request = new DistributionRequest(4, 2, 6, RequestStatus.PENDING, LocalDateTime.now());
        try {
            ratingService.rateDistributor(event, request, 5, "");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Може да се оценява само разпространител с приета заявка", e.getMessage());
        }
    }
}

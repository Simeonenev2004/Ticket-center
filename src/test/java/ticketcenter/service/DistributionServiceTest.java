package ticketcenter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ticketcenter.model.DistributionRequest;
import ticketcenter.model.Distributor;
import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.model.RequestStatus;

/**
 * Тестове за проверките в {@link DistributionService}, които се правят преди достъп до базата.
 */
public class DistributionServiceTest {

    private DistributionService distributionService = new DistributionService();

    /**
     * Създава разпространител за тестовете.
     *
     * @return тестовият разпространител
     */
    private Distributor createDistributor() {
        return new Distributor(5, "dist2", "hash", "Десислава Колева", null, null, 7.5);
    }

    /**
     * Проверява, че заявка без събитие не се приема.
     */
    @Test
    public void sendRequestWithoutEventThrows() {
        try {
            distributionService.sendRequest(null, createDistributor());
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Изберете събитие и разпространител", e.getMessage());
        }
    }

    /**
     * Проверява, че заявка за приключило събитие не се приема.
     */
    @Test
    public void sendRequestForFinishedEventThrows() {
        Event event = new Event(3, 3, "Левски — ЦСКА", "Спорт", LocalDateTime.now().minusDays(10), "София",
                EventStatus.FINISHED, 10);
        try {
            distributionService.sendRequest(event, createDistributor());
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Не може да се изпращат заявки за приключило или отменено събитие", e.getMessage());
        }
    }

    /**
     * Проверява, че вече приета заявка не може да се приеме отново.
     */
    @Test
    public void acceptAlreadyAcceptedRequestThrows() {
        DistributionRequest request = new DistributionRequest(1, 1, 4, RequestStatus.ACCEPTED, LocalDateTime.now());
        try {
            distributionService.acceptRequest(request);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Заявката вече е обработена", e.getMessage());
        }
    }
}

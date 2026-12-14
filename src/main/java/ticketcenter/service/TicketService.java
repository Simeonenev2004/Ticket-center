package ticketcenter.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.EventDao;
import ticketcenter.dao.SeatCategoryDao;
import ticketcenter.dao.TicketDao;
import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.model.SeatCategory;
import ticketcenter.model.Ticket;
import ticketcenter.util.Session;

/**
 * Услуга за продажба на билети от влезлия разпространител.
 */
public class TicketService {

    private static final Logger logger = LogManager.getLogger(TicketService.class);

    private EventDao eventDao = new EventDao();
    private SeatCategoryDao seatCategoryDao = new SeatCategoryDao();
    private TicketDao ticketDao = new TicketDao();

    /**
     * Връща събитията, за които влезлият разпространител може да продава билети.
     *
     * @return списък със събитията, подредени по дата
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Event> getEventsForSale() {
        return eventDao.findForSale(Session.getCurrentUser().getId());
    }

    /**
     * Връща видовете места на дадено събитие.
     *
     * @param eventId идентификаторът на събитието
     * @return списък с видовете места
     * @throws RuntimeException при грешка с базата данни
     */
    public List<SeatCategory> getSeatCategories(int eventId) {
        return seatCategoryDao.findByEvent(eventId);
    }

    /**
     * Връща номерата на свободните места за даден вид места.
     *
     * @param category видът места
     * @return списък с номерата на свободните места
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Integer> getFreeSeats(SeatCategory category) {
        List<Integer> takenSeats = ticketDao.findTakenSeats(category.getId());
        List<Integer> freeSeats = new ArrayList<>();
        for (int i = 1; i <= category.getSeatCount(); i++) {
            if (!takenSeats.contains(i)) {
                freeSeats.add(i);
            }
        }
        return freeSeats;
    }

    /**
     * Продава билет за избраното място след проверка на данните.
     *
     * @param event      събитието
     * @param category   видът места
     * @param seatNumber номерът на мястото
     * @param buyerName  името на купувача
     * @param buyerPhone телефонът на купувача
     * @param buyerEmail имейлът на купувача
     * @return продаденият билет
     * @throws IllegalArgumentException ако данните не са попълнени, събитието не е в продажба или е минало,
     *                                  мястото е заето или купувачът е достигнал ограничението
     * @throws RuntimeException         при грешка с базата данни
     */
    public Ticket sellTicket(Event event, SeatCategory category, Integer seatNumber, String buyerName,
                             String buyerPhone, String buyerEmail) {
        if (event == null || category == null || seatNumber == null) {
            throw new IllegalArgumentException("Изберете събитие, вид места и място");
        }
        if (isEmpty(buyerName) || isEmpty(buyerPhone)) {
            throw new IllegalArgumentException("Попълнете име и телефон на купувача");
        }
        if (event.getStatus() != EventStatus.ON_SALE) {
            throw new IllegalArgumentException("Събитието не е в продажба");
        }
        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Събитието вече е минало");
        }
        if (ticketDao.isSeatTaken(category.getId(), seatNumber)) {
            throw new IllegalArgumentException("Мястото вече е заето");
        }
        int count = ticketDao.countByBuyer(event.getId(), buyerPhone.trim());
        int max = event.getMaxTicketsPerBuyer();
        if (count >= max) {
            throw new IllegalArgumentException("Купувачът вече има " + count + " билета за това събитие (ограничение "
                    + max + ")");
        }
        String email = null;
        if (!isEmpty(buyerEmail)) {
            email = buyerEmail.trim();
        }
        Ticket ticket = new Ticket(0, event.getId(), category.getId(), seatNumber, Session.getCurrentUser().getId(),
                buyerName.trim(), buyerPhone.trim(), email, category.getPrice(), LocalDateTime.now());
        ticketDao.insert(ticket);
        logger.info("Продаден билет за събитие " + event.getId() + ", място " + seatNumber + " ("
                + category.getName() + ")");
        return ticket;
    }

    /**
     * Проверява дали текстът е празен.
     *
     * @param text текстът за проверка
     * @return true, ако текстът е null или съдържа само интервали
     */
    private boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }
}

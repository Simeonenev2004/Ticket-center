package ticketcenter.service;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.EventDao;
import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.util.Session;

/**
 * Услуга за управление на събитията на влезлия организатор.
 */
public class EventService {

    private static final Logger logger = LogManager.getLogger(EventService.class);

    private EventDao eventDao = new EventDao();

    /**
     * Връща събитията на влезлия организатор.
     *
     * @return списък със събитията, подредени по дата
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Event> getMyEvents() {
        return eventDao.findByOrganizer(Session.getCurrentUser().getId());
    }

    /**
     * Създава ново събитие на влезлия организатор след проверка на данните.
     *
     * @param title              заглавие
     * @param eventType          вид на събитието
     * @param eventDate          дата и час (в бъдещето)
     * @param location           място на провеждане
     * @param status             състояние на събитието
     * @param maxTicketsPerBuyer най-много билети за един купувач (поне 1)
     * @throws IllegalArgumentException ако данните не са попълнени правилно
     * @throws RuntimeException         при грешка с базата данни
     */
    public void createEvent(String title, String eventType, LocalDateTime eventDate, String location,
                            EventStatus status, int maxTicketsPerBuyer) {
        if (isEmpty(title) || isEmpty(eventType) || isEmpty(location)) {
            throw new IllegalArgumentException("Попълнете заглавие, вид и място");
        }
        if (eventDate == null || status == null) {
            throw new IllegalArgumentException("Изберете дата и статус");
        }
        if (!eventDate.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Датата трябва да е в бъдещето");
        }
        if (maxTicketsPerBuyer < 1) {
            throw new IllegalArgumentException("Ограничението трябва да е поне 1 билет");
        }
        Event event = new Event(0, Session.getCurrentUser().getId(), title.trim(), eventType.trim(), eventDate,
                location.trim(), status, maxTicketsPerBuyer);
        int id = eventDao.insert(event);
        logger.info("Създадено събитие: " + event.getTitle() + " (id " + id + ")");
    }

    /**
     * Променя данните на съществуващо събитие. Датата може да е и в миналото.
     *
     * @param event              събитието, което се променя
     * @param title              ново заглавие
     * @param eventType          нов вид
     * @param eventDate          нови дата и час
     * @param location           ново място
     * @param status             ново състояние
     * @param maxTicketsPerBuyer ново ограничение (поне 1)
     * @throws IllegalArgumentException ако данните не са попълнени правилно
     * @throws RuntimeException         при грешка с базата данни
     */
    public void updateEvent(Event event, String title, String eventType, LocalDateTime eventDate, String location,
                            EventStatus status, int maxTicketsPerBuyer) {
        if (isEmpty(title) || isEmpty(eventType) || isEmpty(location)) {
            throw new IllegalArgumentException("Попълнете заглавие, вид и място");
        }
        if (eventDate == null || status == null) {
            throw new IllegalArgumentException("Изберете дата и статус");
        }
        if (maxTicketsPerBuyer < 1) {
            throw new IllegalArgumentException("Ограничението трябва да е поне 1 билет");
        }
        event.setTitle(title.trim());
        event.setEventType(eventType.trim());
        event.setEventDate(eventDate);
        event.setLocation(location.trim());
        event.setStatus(status);
        event.setMaxTicketsPerBuyer(maxTicketsPerBuyer);
        eventDao.update(event);
        logger.info("Променено събитие: " + event.getTitle() + " (id " + event.getId() + ")");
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

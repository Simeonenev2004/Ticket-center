package ticketcenter.service;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.EventDao;
import ticketcenter.dao.SeatCategoryDao;
import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.model.SeatCategory;
import ticketcenter.util.Session;

/**
 * Услуга за управление на събитията на влезлия организатор.
 */
public class EventService {

    private static final Logger logger = LogManager.getLogger(EventService.class);

    private EventDao eventDao = new EventDao();
    private SeatCategoryDao seatCategoryDao = new SeatCategoryDao();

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
     * Връща видовете места на дадено събитие.
     *
     * @param eventId идентификаторът на събитието
     * @return списък с видовете места, като най-скъпите са първи
     * @throws RuntimeException при грешка с базата данни
     */
    public List<SeatCategory> getSeatCategories(int eventId) {
        return seatCategoryDao.findByEvent(eventId);
    }

    /**
     * Добавя нов вид места към събитие след проверка на данните.
     *
     * @param event     събитието
     * @param name      името на вида места
     * @param seatCount броят места (поне 1)
     * @param price     цената на едно място (не по-малка от 0)
     * @throws IllegalArgumentException ако не е избрано събитие или данните не са попълнени правилно
     * @throws RuntimeException         при грешка с базата данни
     */
    public void addSeatCategory(Event event, String name, int seatCount, double price) {
        if (event == null) {
            throw new IllegalArgumentException("Изберете събитие");
        }
        if (isEmpty(name)) {
            throw new IllegalArgumentException("Попълнете вид места");
        }
        if (seatCount < 1) {
            throw new IllegalArgumentException("Броят места трябва да е поне 1");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Цената не може да е отрицателна");
        }
        SeatCategory category = new SeatCategory(0, event.getId(), name.trim(), seatCount, price);
        seatCategoryDao.insert(category);
        logger.info("Добавен вид места: " + category.getName() + " за събитие " + event.getId());
    }

    /**
     * Променя вид места. Броят места не може да стане по-малък от продадените билети.
     *
     * @param category  видът места, който се променя
     * @param name      новото име
     * @param seatCount новият брой места (поне 1)
     * @param price     новата цена (не по-малка от 0)
     * @throws IllegalArgumentException ако не е избран вид места, данните не са попълнени правилно
     *                                  или новият брой е по-малък от продадените билети
     * @throws RuntimeException         при грешка с базата данни
     */
    public void updateSeatCategory(SeatCategory category, String name, int seatCount, double price) {
        if (category == null) {
            throw new IllegalArgumentException("Изберете вид места от таблицата");
        }
        if (isEmpty(name)) {
            throw new IllegalArgumentException("Попълнете вид места");
        }
        if (seatCount < 1) {
            throw new IllegalArgumentException("Броят места трябва да е поне 1");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Цената не може да е отрицателна");
        }
        int sold = seatCategoryDao.countSoldTickets(category.getId());
        if (seatCount < sold) {
            throw new IllegalArgumentException("За този вид места има продадени " + sold + " билета");
        }
        category.setName(name.trim());
        category.setSeatCount(seatCount);
        category.setPrice(price);
        seatCategoryDao.update(category);
        logger.info("Променен вид места: " + category.getName() + " (id " + category.getId() + ")");
    }

    /**
     * Изтрива вид места, ако за него няма продадени билети.
     *
     * @param category видът места, който се изтрива
     * @throws IllegalArgumentException ако не е избран вид места или за него има продадени билети
     * @throws RuntimeException         при грешка с базата данни
     */
    public void deleteSeatCategory(SeatCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Изберете вид места от таблицата");
        }
        if (seatCategoryDao.countSoldTickets(category.getId()) > 0) {
            throw new IllegalArgumentException("Не може да се изтрие вид места с продадени билети");
        }
        seatCategoryDao.delete(category.getId());
        logger.info("Изтрит вид места: " + category.getName() + " (id " + category.getId() + ")");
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

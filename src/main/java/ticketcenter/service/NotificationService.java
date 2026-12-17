package ticketcenter.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.EventDao;
import ticketcenter.dao.NotificationDao;
import ticketcenter.dao.SeatCategoryDao;
import ticketcenter.dao.TicketDao;
import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.model.Notification;
import ticketcenter.model.NotificationType;
import ticketcenter.model.Role;
import ticketcenter.model.SeatCategory;
import ticketcenter.model.User;
import ticketcenter.util.Session;

/**
 * Услуга за известията на влезлия потребител и за автоматичното им създаване.
 */
public class NotificationService {

    private static final Logger logger = LogManager.getLogger(NotificationService.class);
    private static final int UPCOMING_DAYS = 3;

    private NotificationDao notificationDao = new NotificationDao();
    private EventDao eventDao = new EventDao();
    private TicketDao ticketDao = new TicketDao();
    private SeatCategoryDao seatCategoryDao = new SeatCategoryDao();

    /**
     * Връща известията на влезлия потребител.
     *
     * @return списък с известията, като най-новите са първи
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Notification> getMyNotifications() {
        return notificationDao.findByUser(Session.getCurrentUser().getId());
    }

    /**
     * Връща броя на непрочетените известия на влезлия потребител.
     *
     * @return броят на непрочетените известия
     * @throws RuntimeException при грешка с базата данни
     */
    public int countMyUnread() {
        return notificationDao.countUnread(Session.getCurrentUser().getId());
    }

    /**
     * Маркира всички известия на влезлия потребител като прочетени.
     *
     * @throws RuntimeException при грешка с базата данни
     */
    public void markAllRead() {
        notificationDao.markAllRead(Session.getCurrentUser().getId());
    }

    /**
     * Проверява дали събитието наближава и още има непродадени места.
     *
     * @param event събитието
     * @param sold  броят на продадените билети
     * @param total общият брой места
     * @param today днешната дата
     * @return true, ако събитието е в продажба, до 3 дни е и има непродадени места
     */
    public boolean isUpcomingWithUnsold(Event event, int sold, int total, LocalDate today) {
        if (event.getStatus() != EventStatus.ON_SALE) {
            return false;
        }
        long days = ChronoUnit.DAYS.between(today, event.getEventDate().toLocalDate());
        if (days < 0 || days > UPCOMING_DAYS) {
            return false;
        }
        return sold < total;
    }

    /**
     * Създава автоматичните известия за влезлия потребител. За организатор: продадените билети
     * за всяко негово събитие в продажба и наближаващите събития с непродадени места.
     * За разпространител: само наближаващите събития, за които продава. Всяко известие
     * се създава най-много веднъж на ден.
     *
     * @throws RuntimeException при грешка с базата данни
     */
    public void generateForCurrentUser() {
        User user = Session.getCurrentUser();
        LocalDate today = LocalDate.now();
        if (user.getRole() == Role.ORGANIZER) {
            List<Event> events = eventDao.findByOrganizer(user.getId());
            for (int i = 0; i < events.size(); i++) {
                Event event = events.get(i);
                if (event.getStatus() == EventStatus.ON_SALE) {
                    int sold = ticketDao.countByEvent(event.getId());
                    int total = countTotalSeats(event.getId());
                    createSalesNotification(user, event, sold, total);
                    if (isUpcomingWithUnsold(event, sold, total, today)) {
                        createUpcomingNotification(user, event, sold, total, today);
                    }
                }
            }
        } else if (user.getRole() == Role.DISTRIBUTOR) {
            List<Event> events = eventDao.findForSale(user.getId());
            for (int i = 0; i < events.size(); i++) {
                Event event = events.get(i);
                int sold = ticketDao.countByEvent(event.getId());
                int total = countTotalSeats(event.getId());
                if (isUpcomingWithUnsold(event, sold, total, today)) {
                    createUpcomingNotification(user, event, sold, total, today);
                }
            }
        }
    }

    /**
     * Смята общия брой места на събитие като сбор от местата на всички видове места.
     *
     * @param eventId идентификаторът на събитието
     * @return общият брой места
     * @throws RuntimeException при грешка с базата данни
     */
    private int countTotalSeats(int eventId) {
        List<SeatCategory> categories = seatCategoryDao.findByEvent(eventId);
        int total = 0;
        for (int i = 0; i < categories.size(); i++) {
            total = total + categories.get(i).getSeatCount();
        }
        return total;
    }

    /**
     * Създава известие „Продадени билети“ за събитието, ако днес още няма такова.
     *
     * @param user  потребителят, за когото е известието
     * @param event събитието
     * @param sold  броят на продадените билети
     * @param total общият брой места
     * @throws RuntimeException при грешка с базата данни
     */
    private void createSalesNotification(User user, Event event, int sold, int total) {
        String messageStart = "„" + event.getTitle() + "“: продадени";
        if (notificationDao.existsToday(user.getId(), NotificationType.SALES_REPORT, messageStart)) {
            return;
        }
        String message = messageStart + " " + sold + " от " + total + " билета";
        notificationDao.insert(new Notification(0, user.getId(), message, NotificationType.SALES_REPORT, false,
                LocalDateTime.now()));
        logger.info("Създадено известие за " + user.getUsername() + ": " + message);
    }

    /**
     * Създава известие „Наближаващо събитие“ за събитието, ако днес още няма такова.
     *
     * @param user  потребителят, за когото е известието
     * @param event събитието
     * @param sold  броят на продадените билети
     * @param total общият брой места
     * @param today днешната дата
     * @throws RuntimeException при грешка с базата данни
     */
    private void createUpcomingNotification(User user, Event event, int sold, int total, LocalDate today) {
        String messageStart = "„" + event.getTitle() + "“ е ";
        if (notificationDao.existsToday(user.getId(), NotificationType.UPCOMING_UNSOLD, messageStart)) {
            return;
        }
        long days = ChronoUnit.DAYS.between(today, event.getEventDate().toLocalDate());
        String when;
        if (days == 0) {
            when = "днес";
        } else if (days == 1) {
            when = "утре";
        } else {
            when = "след " + days + " дни";
        }
        String message = messageStart + when + " (" + event.getFormattedDate() + ") и има "
                + (total - sold) + " непродадени места";
        notificationDao.insert(new Notification(0, user.getId(), message, NotificationType.UPCOMING_UNSOLD, false,
                LocalDateTime.now()));
        logger.info("Създадено известие за " + user.getUsername() + ": " + message);
    }
}

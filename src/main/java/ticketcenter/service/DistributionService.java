package ticketcenter.service;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.DistributionRequestDao;
import ticketcenter.dao.NotificationDao;
import ticketcenter.model.DistributionRequest;
import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.model.Notification;
import ticketcenter.model.NotificationType;
import ticketcenter.model.RequestStatus;
import ticketcenter.model.User;
import ticketcenter.util.Session;

/**
 * Услуга за заявките, с които организаторът определя разпространители за свое събитие.
 */
public class DistributionService {

    private static final Logger logger = LogManager.getLogger(DistributionService.class);

    private DistributionRequestDao requestDao = new DistributionRequestDao();
    private NotificationDao notificationDao = new NotificationDao();

    /**
     * Връща заявките за дадено събитие.
     *
     * @param eventId идентификаторът на събитието
     * @return списък със заявките
     * @throws RuntimeException при грешка с базата данни
     */
    public List<DistributionRequest> getRequestsForEvent(int eventId) {
        return requestDao.findByEvent(eventId);
    }

    /**
     * Връща заявките към влезлия разпространител.
     *
     * @return списък със заявките, като най-новите са първи
     * @throws RuntimeException при грешка с базата данни
     */
    public List<DistributionRequest> getMyRequests() {
        return requestDao.findByDistributor(Session.getCurrentUser().getId());
    }

    /**
     * Изпраща заявка към разпространител за събитие и му записва известие.
     *
     * @param event       събитието
     * @param distributor разпространителят
     * @throws IllegalArgumentException ако не е избрано събитие или разпространител, събитието е приключило
     *                                  или отменено, или вече има такава заявка
     * @throws RuntimeException         при грешка с базата данни
     */
    public void sendRequest(Event event, User distributor) {
        if (event == null || distributor == null) {
            throw new IllegalArgumentException("Изберете събитие и разпространител");
        }
        if (event.getStatus() == EventStatus.FINISHED || event.getStatus() == EventStatus.CANCELLED) {
            throw new IllegalArgumentException("Не може да се изпращат заявки за приключило или отменено събитие");
        }
        if (requestDao.exists(event.getId(), distributor.getId())) {
            throw new IllegalArgumentException("Към този разпространител вече има заявка за събитието");
        }
        DistributionRequest request = new DistributionRequest(0, event.getId(), distributor.getId(),
                RequestStatus.PENDING, LocalDateTime.now());
        requestDao.insert(request);
        String message = "Нова заявка за „" + event.getTitle() + "“ от " + Session.getCurrentUser().getFullName();
        Notification notification = new Notification(0, distributor.getId(), message, NotificationType.NEW_REQUEST,
                false, LocalDateTime.now());
        notificationDao.insert(notification);
        logger.info("Изпратена заявка за събитие " + event.getId() + " към " + distributor.getUsername());
    }

    /**
     * Приема чакаща заявка.
     *
     * @param request заявката
     * @throws IllegalArgumentException ако не е избрана заявка или тя вече е обработена
     * @throws RuntimeException         при грешка с базата данни
     */
    public void acceptRequest(DistributionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Изберете заявка от таблицата");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException("Заявката вече е обработена");
        }
        requestDao.updateStatus(request.getId(), RequestStatus.ACCEPTED);
        request.setStatus(RequestStatus.ACCEPTED);
        logger.info("Приета заявка " + request.getId());
    }

    /**
     * Отказва чакаща заявка.
     *
     * @param request заявката
     * @throws IllegalArgumentException ако не е избрана заявка или тя вече е обработена
     * @throws RuntimeException         при грешка с базата данни
     */
    public void rejectRequest(DistributionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Изберете заявка от таблицата");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException("Заявката вече е обработена");
        }
        requestDao.updateStatus(request.getId(), RequestStatus.REJECTED);
        request.setStatus(RequestStatus.REJECTED);
        logger.info("Отказана заявка " + request.getId());
    }
}

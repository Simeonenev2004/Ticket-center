package ticketcenter.service;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.DistributionRequestDao;
import ticketcenter.dao.RatingDao;
import ticketcenter.model.DistributionRequest;
import ticketcenter.model.Event;
import ticketcenter.model.Rating;
import ticketcenter.model.RequestStatus;
import ticketcenter.util.Session;

/**
 * Услуга за оценяване на разпространителите от организатора и за техния рейтинг.
 */
public class RatingService {

    private static final Logger logger = LogManager.getLogger(RatingService.class);

    private RatingDao ratingDao = new RatingDao();
    private DistributionRequestDao requestDao = new DistributionRequestDao();

    /**
     * Връща оценките, дадени от влезлия организатор.
     *
     * @return списък с оценките, подредени по заглавие на събитието
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Rating> getMyRatings() {
        return ratingDao.findByOrganizer(Session.getCurrentUser().getId());
    }

    /**
     * Връща приетите заявки за дадено събитие.
     *
     * @param eventId идентификаторът на събитието
     * @return списък само със заявките със състояние „Приета“
     * @throws RuntimeException при грешка с базата данни
     */
    public List<DistributionRequest> getAcceptedRequests(int eventId) {
        List<DistributionRequest> requests = requestDao.findByEvent(eventId);
        List<DistributionRequest> accepted = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i).getStatus() == RequestStatus.ACCEPTED) {
                accepted.add(requests.get(i));
            }
        }
        return accepted;
    }

    /**
     * Записва оценка на разпространител за събитие.
     *
     * @param event   събитието
     * @param request приетата заявка на разпространителя
     * @param score   оценката от 1 до 5
     * @param comment коментар към оценката (може да е празен)
     * @throws IllegalArgumentException ако не е избрано събитие, разпространител или оценка, заявката не е приета,
     *                                  разпространителят вече е оценен или оценката не е от 1 до 5
     * @throws RuntimeException         при грешка с базата данни
     */
    public void rateDistributor(Event event, DistributionRequest request, Integer score, String comment) {
        if (event == null || request == null) {
            throw new IllegalArgumentException("Изберете събитие и разпространител");
        }
        if (score == null) {
            throw new IllegalArgumentException("Изберете оценка");
        }
        if (request.getStatus() != RequestStatus.ACCEPTED) {
            throw new IllegalArgumentException("Може да се оценява само разпространител с приета заявка");
        }
        if (ratingDao.exists(event.getId(), request.getDistributorId())) {
            throw new IllegalArgumentException("Този разпространител вече е оценен за събитието");
        }
        String text = null;
        if (comment != null && !comment.trim().isEmpty()) {
            text = comment.trim();
        }
        Rating rating = new Rating(0, event.getId(), request.getDistributorId(), Session.getCurrentUser().getId(),
                score, text);
        ratingDao.insert(rating);
        logger.info("Записана оценка " + score + " за разпространител " + request.getDistributorId()
                + " за събитие " + event.getId());
    }

    /**
     * Връща средната оценка на разпространител.
     *
     * @param distributorId идентификаторът на разпространителя
     * @return средната оценка или 0, ако няма оценки
     * @throws RuntimeException при грешка с базата данни
     */
    public double getAverageRating(int distributorId) {
        return ratingDao.getAverage(distributorId);
    }

    /**
     * Връща броя на оценките на разпространител.
     *
     * @param distributorId идентификаторът на разпространителя
     * @return броят на оценките
     * @throws RuntimeException при грешка с базата данни
     */
    public int countRatings(int distributorId) {
        return ratingDao.countByDistributor(distributorId);
    }
}

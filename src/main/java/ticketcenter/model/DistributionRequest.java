package ticketcenter.model;

import java.time.LocalDateTime;

/**
 * Заявка към разпространител да продава билети за събитие.
 */
public class DistributionRequest {

    private int id;
    private int eventId;
    private int distributorId;
    private RequestStatus status;
    private LocalDateTime createdAt;

    /**
     * Създава заявка с всички данни.
     *
     * @param id            идентификатор в базата (0 за нова заявка)
     * @param eventId       идентификатор на събитието
     * @param distributorId идентификатор на разпространителя
     * @param status        състояние на заявката
     * @param createdAt     дата и час на създаване
     */
    public DistributionRequest(int id, int eventId, int distributorId, RequestStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.eventId = eventId;
        this.distributorId = distributorId;
        this.status = status;
        this.createdAt = createdAt;
    }

    /**
     * Връща идентификатора на заявката.
     *
     * @return идентификаторът
     */
    public int getId() {
        return id;
    }

    /**
     * Задава идентификатора на заявката.
     *
     * @param id новият идентификатор
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Връща идентификатора на събитието.
     *
     * @return идентификаторът на събитието
     */
    public int getEventId() {
        return eventId;
    }

    /**
     * Задава идентификатора на събитието.
     *
     * @param eventId новият идентификатор на събитието
     */
    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    /**
     * Връща идентификатора на разпространителя.
     *
     * @return идентификаторът на разпространителя
     */
    public int getDistributorId() {
        return distributorId;
    }

    /**
     * Задава идентификатора на разпространителя.
     *
     * @param distributorId новият идентификатор на разпространителя
     */
    public void setDistributorId(int distributorId) {
        this.distributorId = distributorId;
    }

    /**
     * Връща състоянието на заявката.
     *
     * @return състоянието
     */
    public RequestStatus getStatus() {
        return status;
    }

    /**
     * Задава състоянието на заявката.
     *
     * @param status новото състояние
     */
    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    /**
     * Връща датата и часа на създаване.
     *
     * @return датата и часът на създаване
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Задава датата и часа на създаване.
     *
     * @param createdAt новите дата и час на създаване
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

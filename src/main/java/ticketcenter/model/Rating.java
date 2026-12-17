package ticketcenter.model;

/**
 * Оценка на разпространител, дадена от организатор за събитие.
 */
public class Rating {

    private int id;
    private int eventId;
    private int distributorId;
    private int organizerId;
    private int score;
    private String comment;
    private String eventTitle;
    private String distributorName;

    /**
     * Създава оценка с всички данни.
     *
     * @param id            идентификатор в базата (0 за нова оценка)
     * @param eventId       идентификатор на събитието
     * @param distributorId идентификатор на оценявания разпространител
     * @param organizerId   идентификатор на организатора, който оценява
     * @param score         оценка от 1 до 5
     * @param comment       коментар към оценката
     * @throws IllegalArgumentException ако оценката не е от 1 до 5
     */
    public Rating(int id, int eventId, int distributorId, int organizerId, int score, String comment) {
        this.id = id;
        this.eventId = eventId;
        this.distributorId = distributorId;
        this.organizerId = organizerId;
        setScore(score);
        this.comment = comment;
    }

    /**
     * Връща идентификатора на оценката.
     *
     * @return идентификаторът
     */
    public int getId() {
        return id;
    }

    /**
     * Задава идентификатора на оценката.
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
     * Връща идентификатора на организатора.
     *
     * @return идентификаторът на организатора
     */
    public int getOrganizerId() {
        return organizerId;
    }

    /**
     * Задава идентификатора на организатора.
     *
     * @param organizerId новият идентификатор на организатора
     */
    public void setOrganizerId(int organizerId) {
        this.organizerId = organizerId;
    }

    /**
     * Връща оценката.
     *
     * @return оценката от 1 до 5
     */
    public int getScore() {
        return score;
    }

    /**
     * Задава оценката.
     *
     * @param score новата оценка от 1 до 5
     * @throws IllegalArgumentException ако оценката не е от 1 до 5
     */
    public void setScore(int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Оценката трябва да е от 1 до 5");
        }
        this.score = score;
    }

    /**
     * Връща коментара към оценката.
     *
     * @return коментарът
     */
    public String getComment() {
        return comment;
    }

    /**
     * Задава коментара към оценката.
     *
     * @param comment новият коментар
     */
    public void setComment(String comment) {
        this.comment = comment;
    }

    /**
     * Връща заглавието на събитието. Попълва се от DAO за показване в таблицата.
     *
     * @return заглавието на събитието
     */
    public String getEventTitle() {
        return eventTitle;
    }

    /**
     * Задава заглавието на събитието. Попълва се от DAO за показване в таблицата.
     *
     * @param eventTitle заглавието на събитието
     */
    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    /**
     * Връща името на разпространителя. Попълва се от DAO за показване в таблицата.
     *
     * @return името на разпространителя
     */
    public String getDistributorName() {
        return distributorName;
    }

    /**
     * Задава името на разпространителя. Попълва се от DAO за показване в таблицата.
     *
     * @param distributorName името на разпространителя
     */
    public void setDistributorName(String distributorName) {
        this.distributorName = distributorName;
    }
}

package ticketcenter.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Събитие, за което се продават билети.
 */
public class Event {

    private int id;
    private int organizerId;
    private String title;
    private String eventType;
    private LocalDateTime eventDate;
    private String location;
    private EventStatus status;
    private int maxTicketsPerBuyer;
    private List<SeatCategory> seatCategories;

    /**
     * Създава събитие с всички данни и празен списък с видове места.
     *
     * @param id                 идентификатор в базата (0 за ново събитие)
     * @param organizerId        идентификатор на организатора
     * @param title              заглавие
     * @param eventType          вид на събитието, например концерт или театър
     * @param eventDate          дата и час на събитието
     * @param location           място на провеждане
     * @param status             състояние на събитието
     * @param maxTicketsPerBuyer най-много билети за един купувач
     */
    public Event(int id, int organizerId, String title, String eventType, LocalDateTime eventDate,
                 String location, EventStatus status, int maxTicketsPerBuyer) {
        this.id = id;
        this.organizerId = organizerId;
        this.title = title;
        this.eventType = eventType;
        this.eventDate = eventDate;
        this.location = location;
        this.status = status;
        this.maxTicketsPerBuyer = maxTicketsPerBuyer;
        this.seatCategories = new ArrayList<>();
    }

    /**
     * Добавя вид места към събитието.
     *
     * @param category видът места, който се добавя
     */
    public void addSeatCategory(SeatCategory category) {
        seatCategories.add(category);
    }

    /**
     * Връща общия брой места от всички видове.
     *
     * @return общият брой места
     */
    public int getTotalSeats() {
        int total = 0;
        for (int i = 0; i < seatCategories.size(); i++) {
            total = total + seatCategories.get(i).getSeatCount();
        }
        return total;
    }

    /**
     * Връща идентификатора на събитието.
     *
     * @return идентификаторът
     */
    public int getId() {
        return id;
    }

    /**
     * Задава идентификатора на събитието.
     *
     * @param id новият идентификатор
     */
    public void setId(int id) {
        this.id = id;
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
     * Връща заглавието.
     *
     * @return заглавието
     */
    public String getTitle() {
        return title;
    }

    /**
     * Задава заглавието.
     *
     * @param title новото заглавие
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Връща вида на събитието.
     *
     * @return видът на събитието
     */
    public String getEventType() {
        return eventType;
    }

    /**
     * Задава вида на събитието.
     *
     * @param eventType новият вид на събитието
     */
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    /**
     * Връща датата и часа на събитието.
     *
     * @return датата и часът
     */
    public LocalDateTime getEventDate() {
        return eventDate;
    }

    /**
     * Задава датата и часа на събитието.
     *
     * @param eventDate новите дата и час
     */
    public void setEventDate(LocalDateTime eventDate) {
        this.eventDate = eventDate;
    }

    /**
     * Връща мястото на провеждане.
     *
     * @return мястото
     */
    public String getLocation() {
        return location;
    }

    /**
     * Задава мястото на провеждане.
     *
     * @param location новото място
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Връща състоянието на събитието.
     *
     * @return състоянието
     */
    public EventStatus getStatus() {
        return status;
    }

    /**
     * Задава състоянието на събитието.
     *
     * @param status новото състояние
     */
    public void setStatus(EventStatus status) {
        this.status = status;
    }

    /**
     * Връща най-многото билети, които един купувач може да купи.
     *
     * @return най-многото билети за купувач
     */
    public int getMaxTicketsPerBuyer() {
        return maxTicketsPerBuyer;
    }

    /**
     * Задава най-многото билети, които един купувач може да купи.
     *
     * @param maxTicketsPerBuyer новото ограничение
     */
    public void setMaxTicketsPerBuyer(int maxTicketsPerBuyer) {
        this.maxTicketsPerBuyer = maxTicketsPerBuyer;
    }

    /**
     * Връща списъка с видовете места.
     *
     * @return списъкът с видове места
     */
    public List<SeatCategory> getSeatCategories() {
        return seatCategories;
    }

    /**
     * Връща датата и часа на събитието във формат dd.MM.yyyy HH:mm.
     *
     * @return форматираните дата и час
     */
    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return eventDate.format(formatter);
    }

    /**
     * Връща заглавието и датата на събитието във формат dd.MM.yyyy HH:mm.
     *
     * @return текстът за показване
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return title + " - " + eventDate.format(formatter);
    }
}

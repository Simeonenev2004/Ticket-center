package ticketcenter.model;

import java.time.LocalDateTime;

/**
 * Продаден билет за събитие.
 */
public class Ticket {

    private int id;
    private int eventId;
    private int seatCategoryId;
    private int seatNumber;
    private int distributorId;
    private String buyerName;
    private String buyerPhone;
    private String buyerEmail;
    private double price;
    private LocalDateTime soldAt;

    /**
     * Създава билет с всички данни.
     *
     * @param id             идентификатор в базата (0 за нов билет)
     * @param eventId        идентификатор на събитието
     * @param seatCategoryId идентификатор на вида места
     * @param seatNumber     номер на мястото
     * @param distributorId  идентификатор на разпространителя, продал билета
     * @param buyerName      име на купувача
     * @param buyerPhone     телефон на купувача
     * @param buyerEmail     имейл на купувача
     * @param price          цена на билета
     * @param soldAt         дата и час на продажбата
     */
    public Ticket(int id, int eventId, int seatCategoryId, int seatNumber, int distributorId,
                  String buyerName, String buyerPhone, String buyerEmail, double price, LocalDateTime soldAt) {
        this.id = id;
        this.eventId = eventId;
        this.seatCategoryId = seatCategoryId;
        this.seatNumber = seatNumber;
        this.distributorId = distributorId;
        this.buyerName = buyerName;
        this.buyerPhone = buyerPhone;
        this.buyerEmail = buyerEmail;
        this.price = price;
        this.soldAt = soldAt;
    }

    /**
     * Връща идентификатора на билета.
     *
     * @return идентификаторът
     */
    public int getId() {
        return id;
    }

    /**
     * Задава идентификатора на билета.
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
     * Връща идентификатора на вида места.
     *
     * @return идентификаторът на вида места
     */
    public int getSeatCategoryId() {
        return seatCategoryId;
    }

    /**
     * Задава идентификатора на вида места.
     *
     * @param seatCategoryId новият идентификатор на вида места
     */
    public void setSeatCategoryId(int seatCategoryId) {
        this.seatCategoryId = seatCategoryId;
    }

    /**
     * Връща номера на мястото.
     *
     * @return номерът на мястото
     */
    public int getSeatNumber() {
        return seatNumber;
    }

    /**
     * Задава номера на мястото.
     *
     * @param seatNumber новият номер на мястото
     */
    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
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
     * Връща името на купувача.
     *
     * @return името на купувача
     */
    public String getBuyerName() {
        return buyerName;
    }

    /**
     * Задава името на купувача.
     *
     * @param buyerName новото име на купувача
     */
    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    /**
     * Връща телефона на купувача.
     *
     * @return телефонът на купувача
     */
    public String getBuyerPhone() {
        return buyerPhone;
    }

    /**
     * Задава телефона на купувача.
     *
     * @param buyerPhone новият телефон на купувача
     */
    public void setBuyerPhone(String buyerPhone) {
        this.buyerPhone = buyerPhone;
    }

    /**
     * Връща имейла на купувача.
     *
     * @return имейлът на купувача
     */
    public String getBuyerEmail() {
        return buyerEmail;
    }

    /**
     * Задава имейла на купувача.
     *
     * @param buyerEmail новият имейл на купувача
     */
    public void setBuyerEmail(String buyerEmail) {
        this.buyerEmail = buyerEmail;
    }

    /**
     * Връща цената на билета.
     *
     * @return цената
     */
    public double getPrice() {
        return price;
    }

    /**
     * Задава цената на билета.
     *
     * @param price новата цена
     */
    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Връща датата и часа на продажбата.
     *
     * @return датата и часът на продажбата
     */
    public LocalDateTime getSoldAt() {
        return soldAt;
    }

    /**
     * Задава датата и часа на продажбата.
     *
     * @param soldAt новите дата и час на продажбата
     */
    public void setSoldAt(LocalDateTime soldAt) {
        this.soldAt = soldAt;
    }
}

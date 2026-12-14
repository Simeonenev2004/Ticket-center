package ticketcenter.model;

/**
 * Вид места за събитие, например VIP, Партер или Балкон.
 */
public class SeatCategory {

    private int id;
    private int eventId;
    private String name;
    private int seatCount;
    private double price;

    /**
     * Създава вид места с всички данни.
     *
     * @param id        идентификатор в базата (0 за нов вид места)
     * @param eventId   идентификатор на събитието
     * @param name      име на вида места
     * @param seatCount брой места от този вид
     * @param price     цена на едно място
     */
    public SeatCategory(int id, int eventId, String name, int seatCount, double price) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.seatCount = seatCount;
        this.price = price;
    }

    /**
     * Връща идентификатора на вида места.
     *
     * @return идентификаторът
     */
    public int getId() {
        return id;
    }

    /**
     * Задава идентификатора на вида места.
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
     * Връща името на вида места.
     *
     * @return името
     */
    public String getName() {
        return name;
    }

    /**
     * Задава името на вида места.
     *
     * @param name новото име
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Връща броя на местата от този вид.
     *
     * @return броят места
     */
    public int getSeatCount() {
        return seatCount;
    }

    /**
     * Задава броя на местата от този вид.
     *
     * @param seatCount новият брой места
     */
    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }

    /**
     * Връща цената на едно място.
     *
     * @return цената
     */
    public double getPrice() {
        return price;
    }

    /**
     * Задава цената на едно място.
     *
     * @param price новата цена
     */
    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Връща цената с два знака след десетичната точка, за да се показва в таблици.
     *
     * @return цената като текст
     */
    public String getFormattedPrice() {
        return String.format("%.2f", price);
    }

    /**
     * Връща името и цената на вида места, например „VIP - 80.00 €“.
     *
     * @return текстът за показване
     */
    @Override
    public String toString() {
        return String.format("%s - %.2f €", name, price);
    }
}

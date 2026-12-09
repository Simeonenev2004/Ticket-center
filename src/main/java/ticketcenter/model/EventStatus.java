package ticketcenter.model;

/**
 * Състояние на събитие.
 */
public enum EventStatus {
    PLANNED("Планирано"),
    ON_SALE("В продажба"),
    FINISHED("Приключило"),
    CANCELLED("Отменено");

    private final String displayName;

    /**
     * Създава състояние с текст за показване на български.
     *
     * @param displayName текстът, с който състоянието се показва на потребителя
     */
    EventStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Връща текста на състоянието на български.
     *
     * @return текстът за показване
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Връща текста на състоянието на български, за да се показва в таблици и падащи менюта.
     *
     * @return текстът за показване
     */
    @Override
    public String toString() {
        return displayName;
    }
}

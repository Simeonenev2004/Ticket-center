package ticketcenter.model;

/**
 * Състояние на заявка към разпространител.
 */
public enum RequestStatus {
    PENDING("Чакаща"),
    ACCEPTED("Приета"),
    REJECTED("Отказана");

    private final String displayName;

    /**
     * Създава състояние с текст за показване на български.
     *
     * @param displayName текстът, с който състоянието се показва на потребителя
     */
    RequestStatus(String displayName) {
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
     * Връща текста на състоянието на български, за да се показва в таблици.
     *
     * @return текстът за показване
     */
    @Override
    public String toString() {
        return displayName;
    }
}

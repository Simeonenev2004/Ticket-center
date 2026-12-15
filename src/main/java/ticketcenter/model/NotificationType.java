package ticketcenter.model;

/**
 * Вид на известие към потребител.
 */
public enum NotificationType {
    NEW_REQUEST("Нова заявка"),
    SALES_REPORT("Продадени билети"),
    UPCOMING_UNSOLD("Наближаващо събитие");

    private final String displayName;

    /**
     * Създава вид известие с текст за показване на български.
     *
     * @param displayName текстът, с който видът се показва на потребителя
     */
    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Връща текста на вида известие на български.
     *
     * @return текстът за показване
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Връща текста на вида известие на български, за да се показва в таблици.
     *
     * @return текстът за показване
     */
    @Override
    public String toString() {
        return displayName;
    }
}

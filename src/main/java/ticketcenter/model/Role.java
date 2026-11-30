package ticketcenter.model;

/**
 * Роля на потребител в системата.
 */
public enum Role {
    ADMIN("Администратор"),
    ORGANIZER("Организатор"),
    DISTRIBUTOR("Разпространител");

    private final String displayName;

    /**
     * Създава роля с текст за показване на български.
     *
     * @param displayName текстът, с който ролята се показва на потребителя
     */
    Role(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Връща текста на ролята на български.
     *
     * @return текстът за показване
     */
    public String getDisplayName() {
        return displayName;
    }
}

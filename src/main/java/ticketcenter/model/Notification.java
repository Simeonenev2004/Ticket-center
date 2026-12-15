package ticketcenter.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Известие към потребител на системата.
 */
public class Notification {

    private int id;
    private int userId;
    private String message;
    private NotificationType type;
    private boolean read;
    private LocalDateTime createdAt;

    /**
     * Създава известие с всички данни.
     *
     * @param id        идентификатор в базата (0 за ново известие)
     * @param userId    идентификатор на потребителя, за когото е известието
     * @param message   текст на известието
     * @param type      вид на известието
     * @param read      дали известието е прочетено
     * @param createdAt дата и час на създаване
     */
    public Notification(int id, int userId, String message, NotificationType type, boolean read,
                        LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.type = type;
        this.read = read;
        this.createdAt = createdAt;
    }

    /**
     * Връща идентификатора на известието.
     *
     * @return идентификаторът
     */
    public int getId() {
        return id;
    }

    /**
     * Задава идентификатора на известието.
     *
     * @param id новият идентификатор
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Връща идентификатора на потребителя.
     *
     * @return идентификаторът на потребителя
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Задава идентификатора на потребителя.
     *
     * @param userId новият идентификатор на потребителя
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Връща текста на известието.
     *
     * @return текстът
     */
    public String getMessage() {
        return message;
    }

    /**
     * Задава текста на известието.
     *
     * @param message новият текст
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Връща вида на известието.
     *
     * @return видът
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Задава вида на известието.
     *
     * @param type новият вид
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Проверява дали известието е прочетено.
     *
     * @return true, ако известието е прочетено
     */
    public boolean isRead() {
        return read;
    }

    /**
     * Задава дали известието е прочетено.
     *
     * @param read true, ако известието е прочетено
     */
    public void setRead(boolean read) {
        this.read = read;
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

    /**
     * Връща датата и часа на създаване във формат dd.MM.yyyy HH:mm.
     *
     * @return датата и часът като текст
     */
    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return createdAt.format(formatter);
    }

    /**
     * Връща „Да“, ако известието е прочетено, и „Не“, ако не е.
     *
     * @return текстът за показване в таблицата
     */
    public String getReadText() {
        if (read) {
            return "Да";
        }
        return "Не";
    }

    /**
     * Връща датата във формат dd.MM.yyyy HH:mm, тире и текста на известието.
     *
     * @return текстът за показване
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return createdAt.format(formatter) + " - " + message;
    }
}

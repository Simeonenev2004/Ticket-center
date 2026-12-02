package ticketcenter.util;

import ticketcenter.model.User;

/**
 * Пази потребителя, който е влязъл в системата.
 */
public class Session {

    private static User currentUser;

    /**
     * Скрит конструктор, за да не се създават обекти от този клас.
     */
    private Session() {
    }

    /**
     * Връща влезлия потребител.
     *
     * @return влезлият потребител или null, ако няма такъв
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Задава влезлия потребител.
     *
     * @param user потребителят, който е влязъл
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Изчиства влезлия потребител при изход от системата.
     */
    public static void logout() {
        currentUser = null;
    }
}

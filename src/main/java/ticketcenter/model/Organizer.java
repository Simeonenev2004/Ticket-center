package ticketcenter.model;

/**
 * Организатор, който създава събития.
 */
public class Organizer extends User {

    /**
     * Създава организатор с всички данни.
     *
     * @param id           идентификатор в базата (0 за нов потребител)
     * @param username     потребителско име
     * @param passwordHash SHA-256 хеш на паролата
     * @param fullName     име и фамилия
     * @param phone        телефон
     * @param email        имейл
     */
    public Organizer(int id, String username, String passwordHash, String fullName, String phone, String email) {
        super(id, username, passwordHash, fullName, phone, email);
    }

    /**
     * Връща ролята на организатора.
     *
     * @return {@link Role#ORGANIZER}
     */
    @Override
    public Role getRole() {
        return Role.ORGANIZER;
    }
}

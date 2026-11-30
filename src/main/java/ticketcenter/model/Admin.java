package ticketcenter.model;

/**
 * Администратор на системата.
 */
public class Admin extends User {

    /**
     * Създава администратор с всички данни.
     *
     * @param id           идентификатор в базата (0 за нов потребител)
     * @param username     потребителско име
     * @param passwordHash SHA-256 хеш на паролата
     * @param fullName     име и фамилия
     * @param phone        телефон
     * @param email        имейл
     */
    public Admin(int id, String username, String passwordHash, String fullName, String phone, String email) {
        super(id, username, passwordHash, fullName, phone, email);
    }

    /**
     * Връща ролята на администратора.
     *
     * @return {@link Role#ADMIN}
     */
    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}

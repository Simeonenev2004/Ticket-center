package ticketcenter.model;

/**
 * Общ клас за всички потребители на системата.
 * Конкретната роля се определя от наследниците.
 */
public abstract class User {

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String phone;
    private String email;

    /**
     * Създава потребител с всички данни.
     *
     * @param id           идентификатор в базата (0 за нов потребител)
     * @param username     потребителско име
     * @param passwordHash SHA-256 хеш на паролата
     * @param fullName     име и фамилия
     * @param phone        телефон
     * @param email        имейл
     */
    public User(int id, String username, String passwordHash, String fullName, String phone, String email) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    /**
     * Връща ролята на потребителя.
     *
     * @return ролята на потребителя
     */
    public abstract Role getRole();

    /**
     * Връща идентификатора на потребителя.
     *
     * @return идентификаторът
     */
    public int getId() {
        return id;
    }

    /**
     * Задава идентификатора на потребителя.
     *
     * @param id новият идентификатор
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Връща потребителското име.
     *
     * @return потребителското име
     */
    public String getUsername() {
        return username;
    }

    /**
     * Задава потребителското име.
     *
     * @param username новото потребителско име
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Връща хеша на паролата.
     *
     * @return хешът на паролата
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Задава хеша на паролата.
     *
     * @param passwordHash новият хеш на паролата
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Връща името и фамилията.
     *
     * @return името и фамилията
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Задава името и фамилията.
     *
     * @param fullName новите име и фамилия
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Връща телефона.
     *
     * @return телефонът
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Задава телефона.
     *
     * @param phone новият телефон
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Връща имейла.
     *
     * @return имейлът
     */
    public String getEmail() {
        return email;
    }

    /**
     * Задава имейла.
     *
     * @param email новият имейл
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Връща името и фамилията на потребителя.
     *
     * @return името и фамилията
     */
    @Override
    public String toString() {
        return fullName;
    }
}

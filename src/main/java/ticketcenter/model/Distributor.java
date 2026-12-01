package ticketcenter.model;

/**
 * Разпространител, който продава билети за събития срещу хонорар.
 */
public class Distributor extends User {

    private double feePercent;

    /**
     * Създава разпространител с всички данни.
     *
     * @param id           идентификатор в базата (0 за нов потребител)
     * @param username     потребителско име
     * @param passwordHash SHA-256 хеш на паролата
     * @param fullName     име и фамилия
     * @param phone        телефон
     * @param email        имейл
     * @param feePercent   хонорар в проценти от продадените билети
     */
    public Distributor(int id, String username, String passwordHash, String fullName, String phone, String email,
                       double feePercent) {
        super(id, username, passwordHash, fullName, phone, email);
        this.feePercent = feePercent;
    }

    /**
     * Връща ролята на разпространителя.
     *
     * @return {@link Role#DISTRIBUTOR}
     */
    @Override
    public Role getRole() {
        return Role.DISTRIBUTOR;
    }

    /**
     * Изчислява хонорара на разпространителя за дадена сума от продажби.
     *
     * @param salesAmount сумата от продадените билети
     * @return хонорарът
     */
    public double calculateFee(double salesAmount) {
        return salesAmount * feePercent / 100;
    }

    /**
     * Връща хонорара в проценти.
     *
     * @return хонорарът в проценти
     */
    public double getFeePercent() {
        return feePercent;
    }

    /**
     * Задава хонорара в проценти.
     *
     * @param feePercent новият хонорар в проценти
     */
    public void setFeePercent(double feePercent) {
        this.feePercent = feePercent;
    }
}

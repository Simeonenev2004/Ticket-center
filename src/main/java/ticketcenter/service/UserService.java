package ticketcenter.service;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.UserDao;
import ticketcenter.model.Distributor;
import ticketcenter.model.Organizer;
import ticketcenter.model.Role;
import ticketcenter.model.User;
import ticketcenter.util.PasswordUtil;

/**
 * Услуга за управление на потребителите, използвана от администратора.
 */
public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);

    private UserDao userDao = new UserDao();

    /**
     * Връща всички разпространители, подредени по име.
     *
     * @return списък с разпространителите
     * @throws RuntimeException при грешка с базата данни
     */
    public List<User> getDistributors() {
        return userDao.findAllByRole(Role.DISTRIBUTOR);
    }

    /**
     * Създава нов разпространител след проверка на данните.
     *
     * @param username   потребителско име
     * @param password   парола (поне 6 символа)
     * @param fullName   име и фамилия
     * @param phone      телефон
     * @param email      имейл
     * @param feePercent хонорар в проценти (от 0 до 100)
     * @throws IllegalArgumentException ако данните не са попълнени правилно или потребителското име е заето
     * @throws RuntimeException         при грешка с базата данни
     */
    public void createDistributor(String username, String password, String fullName, String phone, String email,
                                  double feePercent) {
        if (isEmpty(username) || isEmpty(password) || isEmpty(fullName)) {
            throw new IllegalArgumentException("Попълнете потребителско име, парола и име");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Паролата трябва да е поне 6 символа");
        }
        checkFee(feePercent);
        if (userDao.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("Потребителското име е заето");
        }
        Distributor distributor = new Distributor(0, username.trim(), PasswordUtil.hash(password), fullName.trim(),
                phone, email, feePercent);
        userDao.insert(distributor);
        logger.info("Създаден разпространител: " + distributor.getUsername());
    }

    /**
     * Променя данните на съществуващ разпространител.
     *
     * @param distributor разпространителят, който се променя
     * @param fullName    ново име и фамилия
     * @param phone       нов телефон
     * @param email       нов имейл
     * @param feePercent  нов хонорар в проценти (от 0 до 100)
     * @throws IllegalArgumentException ако името е празно или хонорарът е извън границите
     * @throws RuntimeException         при грешка с базата данни
     */
    public void updateDistributor(Distributor distributor, String fullName, String phone, String email,
                                  double feePercent) {
        if (isEmpty(fullName)) {
            throw new IllegalArgumentException("Попълнете име");
        }
        checkFee(feePercent);
        distributor.setFullName(fullName.trim());
        distributor.setPhone(phone);
        distributor.setEmail(email);
        distributor.setFeePercent(feePercent);
        userDao.update(distributor);
        logger.info("Променен разпространител: " + distributor.getUsername());
    }

    /**
     * Връща всички организатори, подредени по име.
     *
     * @return списък с организаторите
     * @throws RuntimeException при грешка с базата данни
     */
    public List<User> getOrganizers() {
        return userDao.findAllByRole(Role.ORGANIZER);
    }

    /**
     * Създава нов организатор след проверка на данните.
     *
     * @param username потребителско име
     * @param password парола (поне 6 символа)
     * @param fullName име и фамилия
     * @param phone    телефон
     * @param email    имейл
     * @throws IllegalArgumentException ако данните не са попълнени правилно или потребителското име е заето
     * @throws RuntimeException         при грешка с базата данни
     */
    public void createOrganizer(String username, String password, String fullName, String phone, String email) {
        if (isEmpty(username) || isEmpty(password) || isEmpty(fullName)) {
            throw new IllegalArgumentException("Попълнете потребителско име, парола и име");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Паролата трябва да е поне 6 символа");
        }
        if (userDao.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("Потребителското име е заето");
        }
        Organizer organizer = new Organizer(0, username.trim(), PasswordUtil.hash(password), fullName.trim(),
                phone, email);
        userDao.insert(organizer);
        logger.info("Създаден организатор: " + organizer.getUsername());
    }

    /**
     * Променя данните на съществуващ организатор.
     *
     * @param organizer организаторът, който се променя
     * @param fullName  ново име и фамилия
     * @param phone     нов телефон
     * @param email     нов имейл
     * @throws IllegalArgumentException ако името е празно
     * @throws RuntimeException         при грешка с базата данни
     */
    public void updateOrganizer(Organizer organizer, String fullName, String phone, String email) {
        if (isEmpty(fullName)) {
            throw new IllegalArgumentException("Попълнете име");
        }
        organizer.setFullName(fullName.trim());
        organizer.setPhone(phone);
        organizer.setEmail(email);
        userDao.update(organizer);
        logger.info("Променен организатор: " + organizer.getUsername());
    }

    /**
     * Променя името, телефона и имейла на влезлия потребител.
     * Хонорарът на разпространител не се променя.
     *
     * @param user     потребителят, който редактира профила си
     * @param fullName ново име и фамилия
     * @param phone    нов телефон
     * @param email    нов имейл
     * @throws IllegalArgumentException ако името е празно
     * @throws RuntimeException         при грешка с базата данни
     */
    public void updateOwnProfile(User user, String fullName, String phone, String email) {
        if (isEmpty(fullName)) {
            throw new IllegalArgumentException("Попълнете име");
        }
        user.setFullName(fullName.trim());
        user.setPhone(phone);
        user.setEmail(email);
        userDao.update(user);
        logger.info("Обновен профил: " + user.getUsername());
    }

    /**
     * Сменя паролата на потребител след проверка на старата парола и на новата.
     *
     * @param user            потребителят, който сменя паролата си
     * @param oldPassword     текущата парола
     * @param newPassword     новата парола (поне 6 символа)
     * @param confirmPassword повторение на новата парола
     * @throws IllegalArgumentException ако старата парола е грешна, новата е къса или не съвпада с потвърждението
     * @throws RuntimeException         при грешка с базата данни
     */
    public void changePassword(User user, String oldPassword, String newPassword, String confirmPassword) {
        if (!PasswordUtil.hash(oldPassword).equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("Старата парола е грешна");
        }
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("Паролата трябва да е поне 6 символа");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Новата парола и потвърждението не съвпадат");
        }
        String newHash = PasswordUtil.hash(newPassword);
        userDao.updatePassword(user.getId(), newHash);
        user.setPasswordHash(newHash);
        logger.info("Сменена парола: " + user.getUsername());
    }

    /**
     * Проверява дали текстът е празен.
     *
     * @param text текстът за проверка
     * @return true, ако текстът е null или съдържа само интервали
     */
    private boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    /**
     * Проверява дали хонорарът е между 0 и 100 процента.
     *
     * @param feePercent хонорарът в проценти
     * @throws IllegalArgumentException ако хонорарът е извън границите
     */
    private void checkFee(double feePercent) {
        if (feePercent < 0 || feePercent > 100) {
            throw new IllegalArgumentException("Хонорарът трябва да е между 0 и 100 %");
        }
    }
}

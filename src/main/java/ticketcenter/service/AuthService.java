package ticketcenter.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.dao.UserDao;
import ticketcenter.model.User;
import ticketcenter.util.PasswordUtil;
import ticketcenter.util.Session;

/**
 * Услуга за вход и изход от системата.
 */
public class AuthService {

    private static final Logger logger = LogManager.getLogger(AuthService.class);

    private UserDao userDao = new UserDao();

    /**
     * Проверява потребителското име и паролата и при успех запомня потребителя в сесията.
     *
     * @param username потребителското име
     * @param password паролата
     * @return влезлият потребител
     * @throws IllegalArgumentException ако има празно поле или данните са грешни
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Въведете потребителско име и парола");
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.hash(password).equals(user.getPasswordHash())) {
            logger.warn("Неуспешен вход: " + username.trim());
            throw new IllegalArgumentException("Грешно потребителско име или парола");
        }
        Session.setCurrentUser(user);
        logger.info("Вход: " + user.getUsername() + " (" + user.getRole().getDisplayName() + ")");
        return user;
    }

    /**
     * Излиза от системата и изчиства сесията.
     */
    public void logout() {
        User user = Session.getCurrentUser();
        if (user != null) {
            logger.info("Изход: " + user.getUsername());
        }
        Session.logout();
    }
}

package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.Notification;
import ticketcenter.util.DbConnection;

/**
 * Клас за работа с известията в базата данни.
 */
public class NotificationDao {

    private static final Logger logger = LogManager.getLogger(NotificationDao.class);

    /**
     * Записва ново непрочетено известие. Датата на създаване се попълва от базата.
     *
     * @param notification известието, което се записва
     * @throws RuntimeException при грешка с базата данни
     */
    public void insert(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, message, type, is_read) VALUES (?, ?, ?, false)";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notification.getUserId());
            statement.setString(2, notification.getMessage());
            statement.setString(3, notification.getType().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при записване на известие: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на известието.");
        }
    }
}

package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.Notification;
import ticketcenter.model.NotificationType;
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

    /**
     * Връща известията на даден потребител, като най-новите са първи.
     *
     * @param userId идентификаторът на потребителя
     * @return списък с известията
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Notification> findByUser(int userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        List<Notification> notifications = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String message = rs.getString("message");
                NotificationType type = NotificationType.valueOf(rs.getString("type"));
                boolean read = rs.getBoolean("is_read");
                LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                notifications.add(new Notification(id, userId, message, type, read, createdAt));
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на известията: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на известията.");
        }
        return notifications;
    }

    /**
     * Връща броя на непрочетените известия на даден потребител.
     *
     * @param userId идентификаторът на потребителя
     * @return броят на непрочетените известия
     * @throws RuntimeException при грешка с базата данни
     */
    public int countUnread(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = false";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Грешка при броене на непрочетените известия: " + e.getMessage());
            throw new RuntimeException("Грешка при броене на известията.");
        }
    }

    /**
     * Маркира всички известия на даден потребител като прочетени.
     *
     * @param userId идентификаторът на потребителя
     * @throws RuntimeException при грешка с базата данни
     */
    public void markAllRead(int userId) {
        String sql = "UPDATE notifications SET is_read = true WHERE user_id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при маркиране на известията като прочетени: " + e.getMessage());
            throw new RuntimeException("Грешка при обновяване на известията.");
        }
    }

    /**
     * Проверява дали потребителят вече има от днес известие от дадения вид,
     * чийто текст започва с подаденото начало.
     *
     * @param userId       идентификаторът на потребителя
     * @param type         видът на известието
     * @param messageStart началото на текста на известието
     * @return true, ако вече има такова известие от днес
     * @throws RuntimeException при грешка с базата данни
     */
    public boolean existsToday(int userId, NotificationType type, String messageStart) {
        String sql = "SELECT id FROM notifications WHERE user_id = ? AND type = ? AND message LIKE ? "
                + "AND created_at >= CURRENT_DATE";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, type.name());
            statement.setString(3, messageStart + "%");
            ResultSet rs = statement.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            logger.error("Грешка при проверка за известие: " + e.getMessage());
            throw new RuntimeException("Грешка при проверка за известие.");
        }
    }
}

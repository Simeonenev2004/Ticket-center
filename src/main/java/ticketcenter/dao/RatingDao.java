package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.Rating;
import ticketcenter.util.DbConnection;

/**
 * Клас за работа с оценките на разпространителите в базата данни.
 */
public class RatingDao {

    private static final Logger logger = LogManager.getLogger(RatingDao.class);

    /**
     * Връща оценките, дадени от организатор, заедно със заглавието на събитието
     * и името на разпространителя, подредени по заглавие.
     *
     * @param organizerId идентификаторът на организатора
     * @return списък с оценките
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Rating> findByOrganizer(int organizerId) {
        String sql = "SELECT r.*, e.title, u.full_name FROM ratings r "
                + "JOIN events e ON e.id = r.event_id "
                + "JOIN users u ON u.id = r.distributor_id "
                + "WHERE r.organizer_id = ? ORDER BY e.title";
        List<Rating> ratings = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, organizerId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int eventId = rs.getInt("event_id");
                int distributorId = rs.getInt("distributor_id");
                int score = rs.getInt("score");
                String comment = rs.getString("comment");
                Rating rating = new Rating(id, eventId, distributorId, organizerId, score, comment);
                rating.setEventTitle(rs.getString("title"));
                rating.setDistributorName(rs.getString("full_name"));
                ratings.add(rating);
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на оценките: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на оценките.");
        }
        return ratings;
    }

    /**
     * Проверява дали разпространителят вече е оценен за даденото събитие.
     *
     * @param eventId       идентификаторът на събитието
     * @param distributorId идентификаторът на разпространителя
     * @return true, ако вече има оценка
     * @throws RuntimeException при грешка с базата данни
     */
    public boolean exists(int eventId, int distributorId) {
        String sql = "SELECT id FROM ratings WHERE event_id = ? AND distributor_id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            statement.setInt(2, distributorId);
            ResultSet rs = statement.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            logger.error("Грешка при проверка за оценка: " + e.getMessage());
            throw new RuntimeException("Грешка при проверка за оценка.");
        }
    }

    /**
     * Записва нова оценка в базата.
     *
     * @param rating оценката, която се записва
     * @throws RuntimeException при грешка с базата данни
     */
    public void insert(Rating rating) {
        String sql = "INSERT INTO ratings (event_id, distributor_id, organizer_id, score, comment) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rating.getEventId());
            statement.setInt(2, rating.getDistributorId());
            statement.setInt(3, rating.getOrganizerId());
            statement.setInt(4, rating.getScore());
            statement.setString(5, rating.getComment());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при записване на оценка: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на оценката.");
        }
    }

    /**
     * Връща средната оценка на разпространител.
     *
     * @param distributorId идентификаторът на разпространителя
     * @return средната оценка или 0, ако няма оценки
     * @throws RuntimeException при грешка с базата данни
     */
    public double getAverage(int distributorId) {
        String sql = "SELECT COALESCE(AVG(score), 0) FROM ratings WHERE distributor_id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, distributorId);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getDouble(1);
        } catch (SQLException e) {
            logger.error("Грешка при смятане на средната оценка: " + e.getMessage());
            throw new RuntimeException("Грешка при смятане на рейтинга.");
        }
    }

    /**
     * Връща броя на оценките на разпространител.
     *
     * @param distributorId идентификаторът на разпространителя
     * @return броят на оценките
     * @throws RuntimeException при грешка с базата данни
     */
    public int countByDistributor(int distributorId) {
        String sql = "SELECT COUNT(*) FROM ratings WHERE distributor_id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, distributorId);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Грешка при броене на оценките: " + e.getMessage());
            throw new RuntimeException("Грешка при броене на оценките.");
        }
    }
}

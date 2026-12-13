package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.SeatCategory;
import ticketcenter.util.DbConnection;

/**
 * Клас за работа с видовете места на събитията в базата данни.
 */
public class SeatCategoryDao {

    private static final Logger logger = LogManager.getLogger(SeatCategoryDao.class);

    /**
     * Връща видовете места на дадено събитие, като най-скъпите са първи.
     *
     * @param eventId идентификаторът на събитието
     * @return списък с видовете места
     * @throws RuntimeException при грешка с базата данни
     */
    public List<SeatCategory> findByEvent(int eventId) {
        String sql = "SELECT * FROM seat_categories WHERE event_id = ? ORDER BY price DESC";
        List<SeatCategory> categories = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                SeatCategory category = new SeatCategory(rs.getInt("id"), eventId, rs.getString("name"),
                        rs.getInt("seat_count"), rs.getDouble("price"));
                categories.add(category);
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на видовете места: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на видовете места.");
        }
        return categories;
    }

    /**
     * Записва нов вид места в базата.
     *
     * @param category видът места, който се записва
     * @throws RuntimeException при грешка с базата данни
     */
    public void insert(SeatCategory category) {
        String sql = "INSERT INTO seat_categories (event_id, name, seat_count, price) VALUES (?, ?, ?, ?)";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, category.getEventId());
            statement.setString(2, category.getName());
            statement.setInt(3, category.getSeatCount());
            statement.setDouble(4, category.getPrice());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при записване на вид места: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на вида места.");
        }
    }

    /**
     * Променя името, броя места и цената на вид места.
     *
     * @param category видът места с новите данни
     * @throws RuntimeException при грешка с базата данни
     */
    public void update(SeatCategory category) {
        String sql = "UPDATE seat_categories SET name = ?, seat_count = ?, price = ? WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getName());
            statement.setInt(2, category.getSeatCount());
            statement.setDouble(3, category.getPrice());
            statement.setInt(4, category.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при промяна на вид места: " + e.getMessage());
            throw new RuntimeException("Грешка при промяна на вида места.");
        }
    }

    /**
     * Изтрива вид места.
     *
     * @param id идентификаторът на вида места
     * @throws RuntimeException при грешка с базата данни
     */
    public void delete(int id) {
        String sql = "DELETE FROM seat_categories WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при изтриване на вид места: " + e.getMessage());
            throw new RuntimeException("Грешка при изтриване на вида места.");
        }
    }

    /**
     * Връща броя на продадените билети за даден вид места.
     *
     * @param seatCategoryId идентификаторът на вида места
     * @return броят на продадените билети
     * @throws RuntimeException при грешка с базата данни
     */
    public int countSoldTickets(int seatCategoryId) {
        String sql = "SELECT COUNT(*) FROM tickets WHERE seat_category_id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, seatCategoryId);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Грешка при броене на продадените билети: " + e.getMessage());
            throw new RuntimeException("Грешка при броене на продадените билети.");
        }
    }
}

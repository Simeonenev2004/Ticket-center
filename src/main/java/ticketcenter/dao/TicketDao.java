package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.Ticket;
import ticketcenter.util.DbConnection;

/**
 * Клас за работа с продадените билети в базата данни.
 */
public class TicketDao {

    private static final Logger logger = LogManager.getLogger(TicketDao.class);

    /**
     * Записва нов билет в базата.
     *
     * @param ticket билетът, който се записва
     * @throws RuntimeException при грешка с базата данни
     */
    public void insert(Ticket ticket) {
        String sql = "INSERT INTO tickets (event_id, seat_category_id, seat_number, distributor_id, buyer_name, "
                + "buyer_phone, buyer_email, price, sold_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ticket.getEventId());
            statement.setInt(2, ticket.getSeatCategoryId());
            statement.setInt(3, ticket.getSeatNumber());
            statement.setInt(4, ticket.getDistributorId());
            statement.setString(5, ticket.getBuyerName());
            statement.setString(6, ticket.getBuyerPhone());
            statement.setString(7, ticket.getBuyerEmail());
            statement.setDouble(8, ticket.getPrice());
            statement.setTimestamp(9, Timestamp.valueOf(ticket.getSoldAt()));
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при записване на билет: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на билета.");
        }
    }

    /**
     * Връща номерата на заетите места за даден вид места.
     *
     * @param seatCategoryId идентификаторът на вида места
     * @return списък с номерата на заетите места
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Integer> findTakenSeats(int seatCategoryId) {
        String sql = "SELECT seat_number FROM tickets WHERE seat_category_id = ?";
        List<Integer> seats = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, seatCategoryId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                seats.add(rs.getInt("seat_number"));
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на заетите места: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на заетите места.");
        }
        return seats;
    }

    /**
     * Проверява дали дадено място вече е продадено.
     *
     * @param seatCategoryId идентификаторът на вида места
     * @param seatNumber     номерът на мястото
     * @return true, ако мястото е заето
     * @throws RuntimeException при грешка с базата данни
     */
    public boolean isSeatTaken(int seatCategoryId, int seatNumber) {
        String sql = "SELECT id FROM tickets WHERE seat_category_id = ? AND seat_number = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, seatCategoryId);
            statement.setInt(2, seatNumber);
            ResultSet rs = statement.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            logger.error("Грешка при проверка на място: " + e.getMessage());
            throw new RuntimeException("Грешка при проверка на мястото.");
        }
    }

    /**
     * Връща колко билета за дадено събитие има купувачът с този телефон.
     *
     * @param eventId    идентификаторът на събитието
     * @param buyerPhone телефонът на купувача
     * @return броят на билетите
     * @throws RuntimeException при грешка с базата данни
     */
    public int countByBuyer(int eventId, String buyerPhone) {
        String sql = "SELECT COUNT(*) FROM tickets WHERE event_id = ? AND buyer_phone = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            statement.setString(2, buyerPhone);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Грешка при броене на билетите на купувач: " + e.getMessage());
            throw new RuntimeException("Грешка при броене на билетите на купувача.");
        }
    }

    /**
     * Връща броя на продадените билети за дадено събитие.
     *
     * @param eventId идентификаторът на събитието
     * @return броят на продадените билети
     * @throws RuntimeException при грешка с базата данни
     */
    public int countByEvent(int eventId) {
        String sql = "SELECT COUNT(*) FROM tickets WHERE event_id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Грешка при броене на продадените билети за събитие: " + e.getMessage());
            throw new RuntimeException("Грешка при броене на продадените билети.");
        }
    }
}

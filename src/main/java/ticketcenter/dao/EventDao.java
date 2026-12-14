package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.Event;
import ticketcenter.model.EventStatus;
import ticketcenter.util.DbConnection;

/**
 * Клас за работа със събитията в базата данни.
 */
public class EventDao {

    private static final Logger logger = LogManager.getLogger(EventDao.class);

    /**
     * Връща събитията на даден организатор, подредени по дата.
     *
     * @param organizerId идентификаторът на организатора
     * @return списък със събитията
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Event> findByOrganizer(int organizerId) {
        String sql = "SELECT * FROM events WHERE organizer_id = ? ORDER BY event_date";
        List<Event> events = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, organizerId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String eventType = rs.getString("event_type");
                LocalDateTime eventDate = rs.getTimestamp("event_date").toLocalDateTime();
                String location = rs.getString("location");
                EventStatus status = EventStatus.valueOf(rs.getString("status"));
                int maxTicketsPerBuyer = rs.getInt("max_tickets_per_buyer");
                events.add(new Event(id, organizerId, title, eventType, eventDate, location, status,
                        maxTicketsPerBuyer));
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на събитията на организатор: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на събитията.");
        }
        return events;
    }

    /**
     * Връща събитията, за които разпространителят може да продава билети: има приета заявка,
     * събитието е в продажба и датата му е в бъдещето. Подредени са по дата.
     *
     * @param distributorId идентификаторът на разпространителя
     * @return списък със събитията
     * @throws RuntimeException при грешка с базата данни
     */
    public List<Event> findForSale(int distributorId) {
        String sql = "SELECT e.* FROM events e JOIN distribution_requests r ON r.event_id = e.id "
                + "WHERE r.distributor_id = ? AND r.status = 'ACCEPTED' AND e.status = 'ON_SALE' "
                + "AND e.event_date > CURRENT_TIMESTAMP ORDER BY e.event_date";
        List<Event> events = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, distributorId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int organizerId = rs.getInt("organizer_id");
                String title = rs.getString("title");
                String eventType = rs.getString("event_type");
                LocalDateTime eventDate = rs.getTimestamp("event_date").toLocalDateTime();
                String location = rs.getString("location");
                EventStatus status = EventStatus.valueOf(rs.getString("status"));
                int maxTicketsPerBuyer = rs.getInt("max_tickets_per_buyer");
                events.add(new Event(id, organizerId, title, eventType, eventDate, location, status,
                        maxTicketsPerBuyer));
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на събитията за продажба: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на събитията.");
        }
        return events;
    }

    /**
     * Намира събитие по идентификатор.
     *
     * @param id идентификаторът на събитието
     * @return събитието или null, ако няма такова
     * @throws RuntimeException при грешка с базата данни
     */
    public Event findById(int id) {
        String sql = "SELECT * FROM events WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                int organizerId = rs.getInt("organizer_id");
                String title = rs.getString("title");
                String eventType = rs.getString("event_type");
                LocalDateTime eventDate = rs.getTimestamp("event_date").toLocalDateTime();
                String location = rs.getString("location");
                EventStatus status = EventStatus.valueOf(rs.getString("status"));
                int maxTicketsPerBuyer = rs.getInt("max_tickets_per_buyer");
                return new Event(id, organizerId, title, eventType, eventDate, location, status, maxTicketsPerBuyer);
            }
            return null;
        } catch (SQLException e) {
            logger.error("Грешка при търсене на събитие: " + e.getMessage());
            throw new RuntimeException("Грешка при търсене на събитие.");
        }
    }

    /**
     * Записва ново събитие в базата.
     *
     * @param event събитието, което се записва
     * @return идентификаторът на новото събитие
     * @throws RuntimeException при грешка с базата данни
     */
    public int insert(Event event) {
        String sql = "INSERT INTO events (organizer_id, title, event_type, event_date, location, status, "
                + "max_tickets_per_buyer) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, event.getOrganizerId());
            statement.setString(2, event.getTitle());
            statement.setString(3, event.getEventType());
            statement.setTimestamp(4, Timestamp.valueOf(event.getEventDate()));
            statement.setString(5, event.getLocation());
            statement.setString(6, event.getStatus().name());
            statement.setInt(7, event.getMaxTicketsPerBuyer());
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt("id");
        } catch (SQLException e) {
            logger.error("Грешка при записване на събитие: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на събитието.");
        }
    }

    /**
     * Обновява заглавието, вида, датата, мястото, състоянието и ограничението на събитие.
     * Организаторът не се променя.
     *
     * @param event събитието с новите данни
     * @throws RuntimeException при грешка с базата данни
     */
    public void update(Event event) {
        String sql = "UPDATE events SET title = ?, event_type = ?, event_date = ?, location = ?, status = ?, "
                + "max_tickets_per_buyer = ? WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, event.getTitle());
            statement.setString(2, event.getEventType());
            statement.setTimestamp(3, Timestamp.valueOf(event.getEventDate()));
            statement.setString(4, event.getLocation());
            statement.setString(5, event.getStatus().name());
            statement.setInt(6, event.getMaxTicketsPerBuyer());
            statement.setInt(7, event.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при обновяване на събитие: " + e.getMessage());
            throw new RuntimeException("Грешка при обновяване на събитието.");
        }
    }
}

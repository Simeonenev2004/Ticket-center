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

import ticketcenter.model.DistributionRequest;
import ticketcenter.model.RequestStatus;
import ticketcenter.util.DbConnection;

/**
 * Клас за работа със заявките към разпространители в базата данни.
 */
public class DistributionRequestDao {

    private static final Logger logger = LogManager.getLogger(DistributionRequestDao.class);

    /**
     * Връща заявките за дадено събитие заедно с името на разпространителя, подредени по дата на създаване.
     *
     * @param eventId идентификаторът на събитието
     * @return списък със заявките
     * @throws RuntimeException при грешка с базата данни
     */
    public List<DistributionRequest> findByEvent(int eventId) {
        String sql = "SELECT r.*, u.full_name FROM distribution_requests r "
                + "JOIN users u ON u.id = r.distributor_id WHERE r.event_id = ? ORDER BY r.created_at";
        List<DistributionRequest> requests = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int distributorId = rs.getInt("distributor_id");
                RequestStatus status = RequestStatus.valueOf(rs.getString("status"));
                LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                DistributionRequest request = new DistributionRequest(id, eventId, distributorId, status, createdAt);
                request.setDistributorName(rs.getString("full_name"));
                requests.add(request);
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на заявките за събитие: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на заявките.");
        }
        return requests;
    }

    /**
     * Връща заявките към даден разпространител заедно със заглавието на събитието
     * и името на организатора, като най-новите са първи.
     *
     * @param distributorId идентификаторът на разпространителя
     * @return списък със заявките
     * @throws RuntimeException при грешка с базата данни
     */
    public List<DistributionRequest> findByDistributor(int distributorId) {
        String sql = "SELECT r.*, e.title, u.full_name FROM distribution_requests r "
                + "JOIN events e ON e.id = r.event_id "
                + "JOIN users u ON u.id = e.organizer_id "
                + "WHERE r.distributor_id = ? ORDER BY r.created_at DESC";
        List<DistributionRequest> requests = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, distributorId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int eventId = rs.getInt("event_id");
                RequestStatus status = RequestStatus.valueOf(rs.getString("status"));
                LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                DistributionRequest request = new DistributionRequest(id, eventId, distributorId, status, createdAt);
                request.setEventTitle(rs.getString("title"));
                request.setOrganizerName(rs.getString("full_name"));
                requests.add(request);
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на заявките на разпространител: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на заявките.");
        }
        return requests;
    }

    /**
     * Проверява дали вече има заявка за дадено събитие към даден разпространител.
     *
     * @param eventId       идентификаторът на събитието
     * @param distributorId идентификаторът на разпространителя
     * @return true, ако заявката вече съществува
     * @throws RuntimeException при грешка с базата данни
     */
    public boolean exists(int eventId, int distributorId) {
        String sql = "SELECT id FROM distribution_requests WHERE event_id = ? AND distributor_id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            statement.setInt(2, distributorId);
            ResultSet rs = statement.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            logger.error("Грешка при проверка за заявка: " + e.getMessage());
            throw new RuntimeException("Грешка при проверка за заявка.");
        }
    }

    /**
     * Записва нова заявка в базата. Датата на създаване се попълва от базата.
     *
     * @param request заявката, която се записва
     * @throws RuntimeException при грешка с базата данни
     */
    public void insert(DistributionRequest request) {
        String sql = "INSERT INTO distribution_requests (event_id, distributor_id, status) VALUES (?, ?, ?)";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, request.getEventId());
            statement.setInt(2, request.getDistributorId());
            statement.setString(3, request.getStatus().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при записване на заявка: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на заявката.");
        }
    }

    /**
     * Сменя състоянието на заявка.
     *
     * @param id     идентификаторът на заявката
     * @param status новото състояние
     * @throws RuntimeException при грешка с базата данни
     */
    public void updateStatus(int id, RequestStatus status) {
        String sql = "UPDATE distribution_requests SET status = ? WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при смяна на състоянието на заявка: " + e.getMessage());
            throw new RuntimeException("Грешка при обновяване на заявката.");
        }
    }
}

package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ticketcenter.model.Admin;
import ticketcenter.model.Distributor;
import ticketcenter.model.Organizer;
import ticketcenter.model.Role;
import ticketcenter.model.User;
import ticketcenter.util.DbConnection;

/**
 * Клас за работа с потребителите в базата данни.
 */
public class UserDao {

    private static final Logger logger = LogManager.getLogger(UserDao.class);

    /**
     * Създава обект от подходящия клас според ролята в текущия ред.
     *
     * @param rs резултатът от заявката, позициониран на ред с потребител
     * @return администратор, организатор или разпространител
     * @throws SQLException     ако колона не може да бъде прочетена
     * @throws RuntimeException ако ролята е непозната
     */
    private User mapUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        String role = rs.getString("role");
        String fullName = rs.getString("full_name");
        String phone = rs.getString("phone");
        String email = rs.getString("email");

        if (role.equals("ADMIN")) {
            return new Admin(id, username, passwordHash, fullName, phone, email);
        } else if (role.equals("ORGANIZER")) {
            return new Organizer(id, username, passwordHash, fullName, phone, email);
        } else if (role.equals("DISTRIBUTOR")) {
            double feePercent = rs.getDouble("fee_percent");
            return new Distributor(id, username, passwordHash, fullName, phone, email, feePercent);
        } else {
            throw new RuntimeException("Непозната роля: " + role);
        }
    }

    /**
     * Намира потребител по потребителско име.
     *
     * @param username потребителското име
     * @return потребителят или null, ако няма такъв
     * @throws RuntimeException при грешка с базата данни
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            logger.error("Грешка при търсене на потребител по име: " + e.getMessage());
            throw new RuntimeException("Грешка при търсене на потребител.", e);
        }
    }

    /**
     * Намира потребител по идентификатор.
     *
     * @param id идентификаторът на потребителя
     * @return потребителят или null, ако няма такъв
     * @throws RuntimeException при грешка с базата данни
     */
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            logger.error("Грешка при търсене на потребител по идентификатор: " + e.getMessage());
            throw new RuntimeException("Грешка при търсене на потребител.", e);
        }
    }

    /**
     * Връща всички потребители с дадена роля, подредени по име.
     *
     * @param role ролята
     * @return списък с потребителите
     * @throws RuntimeException при грешка с базата данни
     */
    public ArrayList<User> findAllByRole(Role role) {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY full_name";
        ArrayList<User> users = new ArrayList<User>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на потребители по роля: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на потребителите.", e);
        }
        return users;
    }

    /**
     * Записва нов потребител в базата.
     *
     * @param user потребителят, който се записва
     * @return идентификаторът на новия потребител
     * @throws RuntimeException при грешка с базата данни
     */
    public int insert(User user) {
        String sql = "INSERT INTO users (username, password_hash, role, full_name, phone, email, fee_percent) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getRole().name());
            statement.setString(4, user.getFullName());
            statement.setString(5, user.getPhone());
            statement.setString(6, user.getEmail());
            if (user instanceof Distributor) {
                Distributor distributor = (Distributor) user;
                statement.setDouble(7, distributor.getFeePercent());
            } else {
                statement.setNull(7, Types.NUMERIC);
            }
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            logger.error("Грешка при записване на потребител: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на потребителя.", e);
        }
    }

    /**
     * Обновява името, телефона, имейла и (за разпространител) хонорара на потребител.
     * Потребителското име, паролата и ролята не се променят.
     *
     * @param user потребителят с новите данни
     * @throws RuntimeException при грешка с базата данни
     */
    public void update(User user) {
        String sql;
        if (user instanceof Distributor) {
            sql = "UPDATE users SET full_name = ?, phone = ?, email = ?, fee_percent = ? WHERE id = ?";
        } else {
            sql = "UPDATE users SET full_name = ?, phone = ?, email = ? WHERE id = ?";
        }
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getPhone());
            statement.setString(3, user.getEmail());
            if (user instanceof Distributor) {
                Distributor distributor = (Distributor) user;
                statement.setDouble(4, distributor.getFeePercent());
                statement.setInt(5, user.getId());
            } else {
                statement.setInt(4, user.getId());
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при обновяване на потребител: " + e.getMessage());
            throw new RuntimeException("Грешка при обновяване на потребителя.", e);
        }
    }
}

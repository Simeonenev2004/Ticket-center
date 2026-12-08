package ticketcenter.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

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
     * Намира потребител по потребителско име.
     *
     * @param username потребителското име
     * @return потребителят или null, ако няма такъв
     * @throws RuntimeException при грешка с базата данни или непозната роля
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String foundUsername = rs.getString("username");
                String passwordHash = rs.getString("password_hash");
                String role = rs.getString("role");
                String fullName = rs.getString("full_name");
                String phone = rs.getString("phone");
                String email = rs.getString("email");
                if (role.equals("ADMIN")) {
                    return new Admin(id, foundUsername, passwordHash, fullName, phone, email);
                } else if (role.equals("ORGANIZER")) {
                    return new Organizer(id, foundUsername, passwordHash, fullName, phone, email);
                } else if (role.equals("DISTRIBUTOR")) {
                    double feePercent = rs.getDouble("fee_percent");
                    return new Distributor(id, foundUsername, passwordHash, fullName, phone, email, feePercent);
                } else {
                    throw new RuntimeException("Непозната роля: " + role);
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Грешка при търсене на потребител по име: " + e.getMessage());
            throw new RuntimeException("Грешка при търсене на потребител.");
        }
    }

    /**
     * Намира потребител по идентификатор.
     *
     * @param id идентификаторът на потребителя
     * @return потребителят или null, ако няма такъв
     * @throws RuntimeException при грешка с базата данни или непозната роля
     */
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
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
            return null;
        } catch (SQLException e) {
            logger.error("Грешка при търсене на потребител по идентификатор: " + e.getMessage());
            throw new RuntimeException("Грешка при търсене на потребител.");
        }
    }

    /**
     * Връща всички потребители с дадена роля, подредени по име.
     *
     * @param role ролята
     * @return списък с потребителите
     * @throws RuntimeException при грешка с базата данни или непозната роля
     */
    public List<User> findAllByRole(Role role) {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY full_name";
        List<User> users = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String passwordHash = rs.getString("password_hash");
                String userRole = rs.getString("role");
                String fullName = rs.getString("full_name");
                String phone = rs.getString("phone");
                String email = rs.getString("email");
                if (userRole.equals("ADMIN")) {
                    users.add(new Admin(id, username, passwordHash, fullName, phone, email));
                } else if (userRole.equals("ORGANIZER")) {
                    users.add(new Organizer(id, username, passwordHash, fullName, phone, email));
                } else if (userRole.equals("DISTRIBUTOR")) {
                    double feePercent = rs.getDouble("fee_percent");
                    users.add(new Distributor(id, username, passwordHash, fullName, phone, email, feePercent));
                } else {
                    throw new RuntimeException("Непозната роля: " + userRole);
                }
            }
        } catch (SQLException e) {
            logger.error("Грешка при зареждане на потребители по роля: " + e.getMessage());
            throw new RuntimeException("Грешка при зареждане на потребителите.");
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
            if (user.getRole() == Role.DISTRIBUTOR) {
                Distributor distributor = (Distributor) user;
                statement.setDouble(7, distributor.getFeePercent());
            } else {
                statement.setNull(7, Types.NUMERIC);
            }
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt("id");
        } catch (SQLException e) {
            logger.error("Грешка при записване на потребител: " + e.getMessage());
            throw new RuntimeException("Грешка при записване на потребителя.");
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
        if (user.getRole() == Role.DISTRIBUTOR) {
            sql = "UPDATE users SET full_name = ?, phone = ?, email = ?, fee_percent = ? WHERE id = ?";
        } else {
            sql = "UPDATE users SET full_name = ?, phone = ?, email = ? WHERE id = ?";
        }
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getPhone());
            statement.setString(3, user.getEmail());
            if (user.getRole() == Role.DISTRIBUTOR) {
                Distributor distributor = (Distributor) user;
                statement.setDouble(4, distributor.getFeePercent());
                statement.setInt(5, user.getId());
            } else {
                statement.setInt(4, user.getId());
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при обновяване на потребител: " + e.getMessage());
            throw new RuntimeException("Грешка при обновяване на потребителя.");
        }
    }

    /**
     * Записва нов хеш на паролата на потребител.
     *
     * @param userId       идентификаторът на потребителя
     * @param passwordHash новият хеш на паролата
     * @throws RuntimeException при грешка с базата данни
     */
    public void updatePassword(int userId, String passwordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Грешка при смяна на паролата: " + e.getMessage());
            throw new RuntimeException("Грешка при смяна на паролата.");
        }
    }
}

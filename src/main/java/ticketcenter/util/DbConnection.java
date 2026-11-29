package ticketcenter.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Помощен клас за създаване на връзки с базата данни PostgreSQL.
 * Настройките за връзка се четат веднъж от файла {@code db.properties}.
 */
public class DbConnection {

    private static final Logger logger = LogManager.getLogger(DbConnection.class);

    private static String url;
    private static String user;
    private static String password;

    /**
     * Скрит конструктор, за да не се създават обекти от този клас.
     */
    private DbConnection() {
    }

    /**
     * Връща нова връзка с базата данни.
     * При първото извикване прочита настройките от {@code db.properties}.
     *
     * @return нова връзка с базата данни
     * @throws RuntimeException ако настройките не могат да се прочетат или връзката не може да се създаде
     */
    public static Connection getConnection() {
        if (url == null) {
            loadProperties();
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            logger.error("Неуспешна връзка с базата данни: " + e.getMessage());
            throw new RuntimeException("Неуспешна връзка с базата данни.", e);
        }
    }

    /**
     * Прочита адреса, потребителя и паролата за базата данни от файла {@code db.properties}
     * и ги запазва в статичните полета на класа.
     *
     * @throws RuntimeException ако файлът липсва или не може да бъде прочетен
     */
    private static void loadProperties() {
        try (InputStream input = DbConnection.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                logger.error("Файлът db.properties не е намерен.");
                throw new RuntimeException("Файлът db.properties не е намерен.");
            }
            Properties properties = new Properties();
            properties.load(input);
            url = properties.getProperty("db.url");
            user = properties.getProperty("db.user");
            password = properties.getProperty("db.password");
        } catch (IOException e) {
            logger.error("Грешка при четене на db.properties: " + e.getMessage());
            throw new RuntimeException("Грешка при четене на настройките за базата данни.", e);
        }
    }
}

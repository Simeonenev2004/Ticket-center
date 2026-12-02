package ticketcenter.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Помощен клас за хеширане на пароли с SHA-256.
 */
public class PasswordUtil {

    /**
     * Скрит конструктор, за да не се създават обекти от този клас.
     */
    private PasswordUtil() {
    }

    /**
     * Изчислява SHA-256 хеша на парола.
     *
     * @param password паролата, която се хешира
     * @return хешът като 64 малки шестнадесетични символа
     * @throws RuntimeException ако алгоритъмът SHA-256 не е наличен
     */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                result.append(String.format("%02x", bytes[i]));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Алгоритъмът SHA-256 не е наличен.", e);
        }
    }
}

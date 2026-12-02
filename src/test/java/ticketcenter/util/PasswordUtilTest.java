package ticketcenter.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

/**
 * Тестове за класа {@link PasswordUtil}.
 */
public class PasswordUtilTest {

    private static final String ADMIN_HASH_FROM_DATA_SQL =
            "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9";

    /**
     * Проверява, че хешът е дълъг 64 символа.
     */
    @Test
    public void hashHasLength64() {
        assertEquals(64, PasswordUtil.hash("admin123").length());
    }

    /**
     * Проверява, че един и същ текст дава един и същ хеш.
     */
    @Test
    public void sameTextGivesSameHash() {
        assertEquals(PasswordUtil.hash("org123"), PasswordUtil.hash("org123"));
    }

    /**
     * Проверява, че различни текстове дават различни хешове.
     */
    @Test
    public void differentTextsGiveDifferentHashes() {
        assertNotEquals(PasswordUtil.hash("org123"), PasswordUtil.hash("dist123"));
    }

    /**
     * Проверява, че хешът на admin123 съвпада с хеша на администратора в data.sql.
     */
    @Test
    public void adminHashMatchesDataSql() {
        assertEquals(ADMIN_HASH_FROM_DATA_SQL, PasswordUtil.hash("admin123"));
    }
}

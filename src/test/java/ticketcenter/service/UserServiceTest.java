package ticketcenter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

import ticketcenter.model.Organizer;
import ticketcenter.util.PasswordUtil;

/**
 * Тестове за проверките в {@link UserService}, които се правят преди достъп до базата.
 */
public class UserServiceTest {

    private UserService userService = new UserService();

    /**
     * Създава организатор с парола org123 за тестовете.
     *
     * @return тестовият организатор
     */
    private Organizer createOrganizer() {
        return new Organizer(2, "org1", PasswordUtil.hash("org123"), "Иван Петров", "0888200201", null);
    }

    /**
     * Проверява, че профил с празно име не се приема.
     */
    @Test
    public void updateOwnProfileWithEmptyNameThrows() {
        try {
            userService.updateOwnProfile(createOrganizer(), "", "0888200201", null);
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Попълнете име", e.getMessage());
        }
    }

    /**
     * Проверява, че грешна стара парола не се приема.
     */
    @Test
    public void changePasswordWithWrongOldPasswordThrows() {
        try {
            userService.changePassword(createOrganizer(), "wrong1", "newpass1", "newpass1");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Старата парола е грешна", e.getMessage());
        }
    }

    /**
     * Проверява, че нова парола под 6 символа не се приема.
     */
    @Test
    public void changePasswordWithShortNewPasswordThrows() {
        try {
            userService.changePassword(createOrganizer(), "org123", "abc", "abc");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Паролата трябва да е поне 6 символа", e.getMessage());
        }
    }

    /**
     * Проверява, че различни нова парола и потвърждение не се приемат.
     */
    @Test
    public void changePasswordWithDifferentConfirmationThrows() {
        try {
            userService.changePassword(createOrganizer(), "org123", "newpass1", "newpass2");
            fail("Трябваше да се хвърли изключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Новата парола и потвърждението не съвпадат", e.getMessage());
        }
    }
}

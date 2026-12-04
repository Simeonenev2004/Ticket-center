package ticketcenter.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Тестове за ролите на потребителите, хонорара на разпространителя и проверката на оценката.
 */
public class UserRoleTest {

    /**
     * Проверява, че всеки вид потребител връща своята роля.
     */
    @Test
    public void eachUserTypeReturnsItsRole() {
        Admin admin = new Admin(0, "admin", "hash", "Администратор", null, null);
        Organizer organizer = new Organizer(0, "org", "hash", "Организатор", null, null);
        Distributor distributor = new Distributor(0, "dist", "hash", "Разпространител", null, null, 5);
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals(Role.ORGANIZER, organizer.getRole());
        assertEquals(Role.DISTRIBUTOR, distributor.getRole());
    }

    /**
     * Проверява, че хонорар 10 % от 200 е 20.
     */
    @Test
    public void distributorFeeIsCalculatedFromPercent() {
        Distributor distributor = new Distributor(0, "dist", "hash", "Разпространител", null, null, 10);
        assertEquals(20.0, distributor.calculateFee(200), 0.0001);
    }

    /**
     * Проверява, че оценка 6 не се приема.
     */
    @Test
    public void ratingAboveFiveThrowsException() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new Rating(0, 1, 4, 2, 6, null);
            }
        });
    }
}

package habittracker.userservice.unit.test.model;

import habittracker.userservice.model.PasswordResetToken;
import habittracker.userservice.model.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PasswordResetTokenTest {

    @Test
    void testGettersAndSetters() {
        User user = new User(); // если User — обычная сущность, просто создаём заглушку
        user.setId(42L);        // если есть setId

        PasswordResetToken token = new PasswordResetToken();
        token.setId(1L);
        token.setToken("abc123");
        token.setUser(user);
        token.setExpiryDate(LocalDateTime.now().plusDays(1));

        assertEquals(1L, token.getId());
        assertEquals("abc123", token.getToken());
        assertEquals(user, token.getUser());
        assertTrue(token.getExpiryDate().isAfter(LocalDateTime.now()));
    }

    @Test
    void testIsExpiredShouldReturnTrue() {
        PasswordResetToken token = new PasswordResetToken();
        token.setExpiryDate(LocalDateTime.now().minusMinutes(5)); // Уже истёк

        assertTrue(token.isExpired(), "Token should be expired");
    }

    @Test
    void testIsExpiredShouldReturnFalse() {
        PasswordResetToken token = new PasswordResetToken();
        token.setExpiryDate(LocalDateTime.now().plusHours(1)); // Ещё действует

        assertFalse(token.isExpired(), "Token should NOT be expired");
    }

    @Test
    void testConstructorWithTokenAndUser() {
        User user = new User();  // если User имеет стандартный конструктор
        PasswordResetToken token = new PasswordResetToken("resetToken123", user);

        assertEquals("resetToken123", token.getToken());
        assertEquals(user, token.getUser());
        assertTrue(token.getExpiryDate().isAfter(LocalDateTime.now()), "Expiry date should be in the future");
    }
}


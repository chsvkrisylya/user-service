package habittracker.userservice.unit.test.service;

import habittracker.userservice.model.PasswordResetToken;
import habittracker.userservice.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class PasswordResetTokenTest {

    private PasswordResetToken passwordResetToken;
    private User mockUser;
    private final String testToken = "test-token-123";
    private final LocalDateTime fixedTime = LocalDateTime.of(2023, 1, 1, 12, 0);

    @BeforeEach
    void setUp() {
        mockUser = mock(User.class);
        passwordResetToken = new PasswordResetToken(testToken, mockUser);
    }

    @Test
    void constructorAndGetters() {
        assertThat(passwordResetToken)
                .isNotNull()
                .extracting(
                        PasswordResetToken::getToken,
                        PasswordResetToken::getUser,
                        PasswordResetToken::getExpiryDate
                )
                .containsExactly(
                        testToken,
                        mockUser,
                        passwordResetToken.getExpiryDate()
                );

        assertThat(passwordResetToken.getExpiryDate())
                .isAfter(LocalDateTime.now());
    }

    @Test
    void builder() {
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(1);
        PasswordResetToken builtToken = PasswordResetToken.builder()
                .id(1L)
                .token("built-token")
                .user(mockUser)
                .expiryDate(expiryDate)
                .build();

        assertThat(builtToken)
                .extracting(
                        PasswordResetToken::getId,
                        PasswordResetToken::getToken,
                        PasswordResetToken::getUser,
                        PasswordResetToken::getExpiryDate
                )
                .containsExactly(
                        1L,
                        "built-token",
                        mockUser,
                        expiryDate
                );
    }

    @Test
    void noArgsConstructor() {
        PasswordResetToken emptyToken = new PasswordResetToken();

        assertThat(emptyToken)
                .extracting(
                        PasswordResetToken::getId,
                        PasswordResetToken::getToken,
                        PasswordResetToken::getUser,
                        PasswordResetToken::getExpiryDate
                )
                .containsOnlyNulls();
    }

    @Test
    void whenNotExpiredThenIsExpiredReturnsFalse() {
        passwordResetToken.setExpiryDate(LocalDateTime.now().plusHours(1));
        assertThat(passwordResetToken.isExpired()).isFalse();
    }

    @Test
    void whenExpiredThenIsExpiredReturnsTrue() {
        passwordResetToken.setExpiryDate(LocalDateTime.now().minusHours(1));
        assertThat(passwordResetToken.isExpired()).isTrue();
    }

    @Test
    void exactlyAtExpiryTimeThenIsExpiredReturnsTrue() {
        passwordResetToken.setExpiryDate(LocalDateTime.now().minusNanos(1));
        assertThat(passwordResetToken.isExpired()).isTrue();
    }

    @Test
    void setters() {
        User newUser = mock(User.class);
        LocalDateTime newExpiry = LocalDateTime.now().plusDays(1);

        passwordResetToken.setId(99L);
        passwordResetToken.setToken("new-token");
        passwordResetToken.setUser(newUser);
        passwordResetToken.setExpiryDate(newExpiry);

        assertThat(passwordResetToken)
                .extracting(
                        PasswordResetToken::getId,
                        PasswordResetToken::getToken,
                        PasswordResetToken::getUser,
                        PasswordResetToken::getExpiryDate
                )
                .containsExactly(
                        99L,
                        "new-token",
                        newUser,
                        newExpiry
                );
    }

    @Test
    void equalsAndHashCode() {
        PasswordResetToken token1 = PasswordResetToken.builder()
                .id(1L)
                .token("token-abc")
                .user(mockUser)
                .expiryDate(fixedTime)
                .build();

        PasswordResetToken token2 = PasswordResetToken.builder()
                .id(1L)
                .token("token-abc")
                .user(mockUser)
                .expiryDate(fixedTime)
                .build();

        assertThat(token1)
                .isEqualTo(token2)
                .hasSameHashCodeAs(token2);
    }

    @Test
    void toStringContainsAllFields() {
        PasswordResetToken token = PasswordResetToken.builder()
                .id(1L)
                .token("token-xyz")
                .user(mockUser)
                .expiryDate(fixedTime)
                .build();

        assertThat(token.toString())
                .contains("PasswordResetToken")
                .contains("id=1")
                .contains("token=token-xyz")
                .contains("expiryDate=" + fixedTime);
    }
}
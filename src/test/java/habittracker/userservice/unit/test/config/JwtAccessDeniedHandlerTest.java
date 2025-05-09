package habittracker.userservice.unit.test.config;

import habittracker.userservice.config.JwtAccessDeniedHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class JwtAccessDeniedHandlerTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private JwtAccessDeniedHandler accessDeniedHandler;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void handleShouldSendForbiddenResponseWhenAccessDenied() throws IOException {
        // Given: исключение AccessDeniedException и мокнутый HTTP-запрос/ответ
        AccessDeniedException exception = new AccessDeniedException("Access denied");

        // When: вызывается метод handle()
        // Then: не выбрасывается исключение и возвращается статус 403 Forbidden
        assertThatNoException().isThrownBy(
                () -> accessDeniedHandler.handle(request, response, exception)
        );

        verify(response).sendError(HttpStatus.FORBIDDEN.value(), "Access Denied");
    }

    @Test
    void handleShouldLogUserDetailsWhenUserIsAuthenticated() throws IOException {
        // Given: в SecurityContext есть аутентифицированный пользователь с ролью
        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
        Collection<GrantedAuthority> authorities = Collections.singleton(authority);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);
        when(request.getRequestURI()).thenReturn("/api/protected");

        // When: вызывается метод handle() при наличии пользователя
        accessDeniedHandler.handle(request, response, new AccessDeniedException("Access denied"));

        // Then: происходит логирование имени пользователя и его ролей
        verify(authentication).getName();
        verify(authentication).getAuthorities();
    }

    @Test
    void handleShouldWorkWhenNoAuthenticationPresent() throws IOException {
        // Given: в SecurityContext отсутствует объект Authentication
        when(securityContext.getAuthentication()).thenReturn(null);

        // When: вызывается метод handle()
        // Then: корректно возвращается статус 403 Forbidden без исключений
        assertThatNoException().isThrownBy(
                () -> accessDeniedHandler.handle(request, response, new AccessDeniedException("Access denied"))
        );

        verify(response).sendError(HttpStatus.FORBIDDEN.value(), "Access Denied");
    }

    @Test
    void handleShouldThrowIOExceptionWhenResponseFails() throws IOException {
        // Given: метод sendError() выбрасывает IOException
        doThrow(new IOException("Simulated IO error")).when(response)
                .sendError(HttpStatus.FORBIDDEN.value(), "Access Denied");

        // When: вызывается метод handle()
        // Then: пробрасывается исключение IOException с ожидаемым сообщением
        assertThatThrownBy(() -> accessDeniedHandler.handle(request, response,
                new AccessDeniedException("Access denied")))
                .isInstanceOf(IOException.class)
                .hasMessage("Simulated IO error");
    }
}
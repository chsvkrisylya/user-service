package habittracker.userservice.unit.test.config;

import feign.FeignException;
import habittracker.userservice.client.AuthServiceClient;
import habittracker.userservice.config.JwtAuthFilter;
import habittracker.userservice.dto.habit.response.JwtValidationResponse;
import habittracker.userservice.model.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

public class JwtAuthFilterTest {

    @Mock
    private AuthServiceClient authServiceClient;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.clearContext(); // Очищаем контекст безопасности перед каждым тестом
    }

    @Test
    public void testDoFilterInternalInvalidToken() throws Exception {
        // Given: заголовок Authorization с невалидным токеном, сервис авторизации бросает FeignException
        String token = "invalid-token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        FeignException feignException = mock(FeignException.NotFound.class);
        when(authServiceClient.validateToken("Bearer " + token)).thenThrow(feignException);

        // When: выполняется фильтрация запроса
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then: фильтрация продолжается, аутентификация не установлена
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testDoFilterInternalValidToken() throws Exception {
        // Given: корректный токен и положительный ответ от AuthService
        String token = "valid-token";
        JwtValidationResponse validationResponse = new JwtValidationResponse();
        validationResponse.setValid(true);
        validationResponse.setUsername("testUser");
        validationResponse.setRoles(Set.of(new Role("ROLE_USER")));

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(authServiceClient.validateToken("Bearer " + token))
                .thenReturn(ResponseEntity.ok(validationResponse));

        // When: выполняется фильтрация запроса
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then: фильтрация продолжается, аутентификация установлена с правильными данными
        verify(filterChain).doFilter(request, response);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertEquals("testUser", authentication.getName());
        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    public void testDoFilterInternalNoToken() throws Exception {
        // Given: отсутствует заголовок Authorization
        when(request.getHeader("Authorization")).thenReturn(null);

        // When: выполняется фильтрация запроса
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then: фильтрация продолжается, аутентификация не установлена
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testDoFilterInternalInvalidJwtResponse() throws Exception {
        // Given: валидный формат токена, но ответ от сервиса — токен невалиден
        String token = "invalid-token";
        JwtValidationResponse validationResponse = new JwtValidationResponse();
        validationResponse.setValid(false);

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(authServiceClient.validateToken("Bearer " + token))
                .thenReturn(ResponseEntity.ok(validationResponse));

        // When: выполняется фильтрация запроса
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then: фильтрация продолжается, аутентификация не устанавливается
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testExtractToken() {
        JwtAuthFilter filter = new JwtAuthFilter(authServiceClient);

        // Given: корректный заголовок Authorization
        when(request.getHeader("Authorization")).thenReturn("Bearer token123");

        // When: извлекается токен
        // Then: возвращается сам токен
        assertEquals("token123", filter.extractToken(request));

        // Given: заголовок без Bearer-префикса
        when(request.getHeader("Authorization")).thenReturn("Invalid token");

        // Then: токен не извлекается
        assertNull(filter.extractToken(request));

        // Given: заголовок отсутствует
        when(request.getHeader("Authorization")).thenReturn(null);

        // Then: токен не извлекается
        assertNull(filter.extractToken(request));
    }
}


package habittracker.userservice.unit.test.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.userservice.config.JwtAuthenticationEntryPoint;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationEntryPointTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private AuthenticationException authException;

    @Mock
    private PrintWriter printWriter;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Test
    void commenceShouldSetCorrectResponseStatusAndContentType() throws Exception {
        // Given: запрос к защищённому URI и доступный PrintWriter в response
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getRequestURI()).thenReturn("/api/protected");

        // When: вызывается метод commence()
        jwtAuthenticationEntryPoint.commence(request, response, authException);

        // Then: статус ответа установлен как 401 и указан тип контента application/json
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(response).setContentType(MediaType.APPLICATION_JSON_VALUE);
    }

    @Test
    void commenceShouldWriteCorrectErrorBody() throws Exception {
        // Given: доступ к PrintWriter, ожидаемый URI запроса
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getRequestURI()).thenReturn("/api/protected");

        // When: вызывается метод commence()
        jwtAuthenticationEntryPoint.commence(request, response, authException);

        // Then: в тело ответа записывается JSON с корректными полями об ошибке
        ArgumentCaptor<Map<String, Object>> bodyCaptor = ArgumentCaptor.forClass(Map.class);
        verify(objectMapper).writeValue(eq(printWriter), bodyCaptor.capture());

        Map<String, Object> body = bodyCaptor.getValue();
        assertThat(body)
                .containsKeys("timestamp", "status", "error", "message", "path")
                .containsEntry("status", HttpServletResponse.SC_UNAUTHORIZED)
                .containsEntry("error", "Unauthorized")
                .containsEntry("message", "Full authentication is required to access this resource")
                .containsEntry("path", "/api/protected");

        // Then: значение поля timestamp валидно и соответствует ISO-формату
        assertThat(body.get("timestamp")).isInstanceOf(String.class);
        assertThatNoException().isThrownBy(() -> Instant.parse((String) body.get("timestamp")));
    }

    @Test
    void commenceShouldHandleIOException() throws Exception {
        // Given: при попытке получить PrintWriter выбрасывается IOException
        when(response.getWriter()).thenThrow(new IOException("Simulated IO error"));

        // When: вызывается метод commence()
        // Then: выбрасывается RuntimeException с причиной IOException
        assertThatThrownBy(() -> jwtAuthenticationEntryPoint.commence(request, response, authException))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(IOException.class)
                .hasMessageContaining("Simulated IO error");
    }

    @Test
    void commenceShouldCloseWriter() throws Exception {
        // Given: доступ к PrintWriter и заданный URI
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getRequestURI()).thenReturn("/api/protected");

        // When: вызывается метод commence()
        jwtAuthenticationEntryPoint.commence(request, response, authException);

        // Then: writer закрывается после записи тела ответа
        verify(printWriter).close();
    }
}
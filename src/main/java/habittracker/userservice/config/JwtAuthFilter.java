package habittracker.userservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import habittracker.userservice.client.AuthServiceClient;
import habittracker.userservice.dto.habit.response.JwtValidationResponse;
import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final AuthServiceClient authServiceClient;

    private ObjectMapper objectMapper;

    @Override
    public void doFilterInternal(HttpServletRequest request,
                                 HttpServletResponse response,
                                 FilterChain filterChain) throws IOException, ServletException, java.io.IOException {

        try {
            String jwt = extractToken(request);
            if (jwt != null) {
                ResponseEntity<JwtValidationResponse> jwtResponse =
                        authServiceClient.validateToken("Bearer " + jwt);

                if (jwtResponse.getStatusCode().is2xxSuccessful()
                        && jwtResponse.getBody() != null
                        && jwtResponse.getBody().isValid()) {

                    JwtValidationResponse validationResponse = jwtResponse.getBody();
                    log.info("Received valid JWT for user: {}, roles: {}",
                            validationResponse.getUsername(), validationResponse.getRoles());

                    List<GrantedAuthority> authorities = validationResponse.getRoles().stream()
                            .map(role -> {
                                String roleName = role.getAuthority(); // Получаем имя роли из объекта
                                String normalizedRole = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
                                log.debug("Normalized role: {} -> {}", roleName, normalizedRole);
                                return new SimpleGrantedAuthority(normalizedRole);
                            })
                            .collect(Collectors.toList());

                    var authentication = new UsernamePasswordAuthenticationToken(
                            validationResponse.getUsername(),
                            null,
                            authorities);

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (FeignException e) {
            log.error("Token validation failed");
        } catch (Exception e) {
            log.error("Cannot set user authentication");
        }
        filterChain.doFilter(request, response);
    }

    public String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
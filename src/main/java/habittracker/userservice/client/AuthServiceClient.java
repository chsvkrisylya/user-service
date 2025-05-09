package habittracker.userservice.client;

import habittracker.userservice.dto.habit.response.JwtValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service", url = "http://localhost:8189")
public interface AuthServiceClient {

    @PostMapping("/api/auth/validate")
    ResponseEntity<JwtValidationResponse> validateToken(
            @RequestHeader("Authorization") String token
    );
}
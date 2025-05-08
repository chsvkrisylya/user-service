package habittracker.userservice.dto.habit.response;

import habittracker.userservice.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtValidationResponse {
    private boolean valid;
    private String username;
    private Set<Role> roles;
}

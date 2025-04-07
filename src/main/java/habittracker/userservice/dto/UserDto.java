package habittracker.userservice.dto;

import java.util.Set;

public record UserDto(
        String username,
        Set<String> roles) {

}

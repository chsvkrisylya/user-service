package habittracker.userservice.dto.habit;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class RequestFromUserServiceDto {

    private Long userId;
    private Long habitId;

    public RequestFromUserServiceDto(Long userId, Long habitId) {
        this.userId = userId;
        this.habitId = habitId;
    }
}

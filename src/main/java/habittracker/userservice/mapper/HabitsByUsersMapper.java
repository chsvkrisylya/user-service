package habittracker.userservice.mapper;

import habittracker.userservice.dto.habit.UsersByHabitsDto;
import habittracker.userservice.dto.habit.response.HabitResponseStatus;
import habittracker.userservice.dto.habit.response.GetUsersByHabitsResponse;
import org.apache.http.HttpStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

import static habittracker.userservice.utils.HabitIntegrationConstants.GET_USERS_BY_HABITS_ID_DESCRIPTION;

@Mapper(componentModel = "spring", imports = HttpStatus.class)
public interface HabitsByUsersMapper {
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "status", expression = "java(toGetUsersByHabitsStatus())")
    GetUsersByHabitsResponse mapToGetUsersByHabitsResponse(UsersByHabitsDto usersByHabitsDto);

    List<GetUsersByHabitsResponse> mapToGetUsersByHabitsList(List<UsersByHabitsDto> userIds);

    default HabitResponseStatus toGetUsersByHabitsStatus() {
        return new HabitResponseStatus(HttpStatus.SC_OK, GET_USERS_BY_HABITS_ID_DESCRIPTION);
    }
}

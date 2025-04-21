package habittracker.userservice.controller;

import habittracker.userservice.dto.habit.HabitDto;
import habittracker.userservice.dto.habit.UsersByHabitsDto;
import habittracker.userservice.dto.habit.response.GetUsersByHabitsResponse;
import habittracker.userservice.mapper.HabitsByUsersMapper;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.HabitIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/search_people")
public class SearchPeopleByHabitsController {

    private final HabitIntegrationService service;
    private final HabitsByUsersMapper mapper;
    private final UserRepository userRepository;

    public SearchPeopleByHabitsController(HabitIntegrationService service,
                                          @Qualifier("habitsByUsersMapper") HabitsByUsersMapper mapper,
                                          UserRepository userRepository) {
        this.service = service;
        this.mapper = mapper;
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/{id}")
    @Operation(summary = "Get users by habits", description = "Получает список пользователей с заданной привычкой")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Users get successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = HabitDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })

    public ResponseEntity<List<GetUsersByHabitsResponse>> doSearchPeople(@PathVariable Long id) {
        List<UsersByHabitsDto> usersIds = service.getUsersByHabitId(id);
        if (usersIds == null || usersIds.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<Long> userIds = usersIds.stream()
                .map(UsersByHabitsDto::getUserId)
                .collect(Collectors.toList());

        Map<Long, String> userIdToUsernameMap = userRepository.findAllById(userIds)
                .stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));

        usersIds.forEach(user -> user.setUsername(userIdToUsernameMap.get(user.getUserId())));
        //  usersIds.forEach(e -> e.setUsername(userRepository. findById(e.getUserId()).get().getUsername()));
        List<GetUsersByHabitsResponse> response = mapper.mapToGetUsersByHabitsList(usersIds);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}

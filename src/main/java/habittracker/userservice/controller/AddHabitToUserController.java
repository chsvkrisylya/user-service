package habittracker.userservice.controller;

import habittracker.userservice.dto.habit.RequestFromUserServiceDto;
import habittracker.userservice.service.HabitIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/habits_by_user")
public class AddHabitToUserController {
    private final HabitIntegrationService service;

    public AddHabitToUserController(HabitIntegrationService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Get habits by User", description = "Получаю id привычки и id юзера")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "HabitId and userId get successfully",
    content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = RequestFromUserServiceDto.class))),
    @ApiResponse(responseCode = "500", description = "Internal server error")
})
    public ResponseEntity<RequestFromUserServiceDto> addHabitToUser(@RequestParam Long habitId,
                                                                    @RequestParam Long userId) {
        return ResponseEntity.ok(service.addHabitToUser(habitId, userId));
    }

}

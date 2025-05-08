package habittracker.userservice.controller;

import habittracker.userservice.dto.UserCreateRequest;
import habittracker.userservice.dto.UserDto;
import habittracker.userservice.model.User;
import habittracker.userservice.service.PasswordResetService;
import habittracker.userservice.service.RoleService;
import habittracker.userservice.service.UserActionLogService;
import habittracker.userservice.service.UserService;
import habittracker.userservice.service.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

//контроллер для неавторизованных пользователей
@Tag(name = "NonAutorized", description = "Операции доступные неавторизованным пользователям")
@RestController
@RequestMapping("/api/auth")
public class NonAutorizedController {
    private final PasswordResetService passwordResetService;
    private final UserService userService;
    private final UserActionLogService userActionLogService;
    private final RoleService roleService;
    private final UserServiceImpl userServiceImpl;

    @Autowired
    public NonAutorizedController(PasswordResetService passwordResetService,
                                  UserService userService,
                                  UserActionLogService userActionLogService,
                                  RoleService roleService,
                                  UserServiceImpl userServiceImpl) {
        this.passwordResetService = passwordResetService;
        this.userService = userService;
        this.userActionLogService = userActionLogService;
        this.roleService = roleService;
        this.userServiceImpl = userServiceImpl;
    }

    @PostMapping("/verify")
    public UserDto verifyCredentials(
            @RequestParam String username,
            @RequestParam String password
    ) {
        return userServiceImpl.verifyCredentials(username, password);
    }

    @GetMapping("/user")
    public UserDto getUserByUsername(@RequestParam String username) {
        return userServiceImpl.getUserDtoByUsername(username);
    }

    @Operation(description = "Метод восстановления пароля для всех пользователей",
            parameters = {
                    @Parameter(name = "email", description = "Email для сброса пароля", required = true)
            })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное удаление пользователя"),
            @ApiResponse(responseCode = "500", description = "Непредвиденная ошибка сервера")
    })
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) throws Exception {
        passwordResetService.forgotPassword(email);
        return ResponseEntity.ok("Forgot Password");
    }

    @Operation(description = "Метод сброса пароля для всех пользователей",
            parameters = {
                    @Parameter(name = "token", description = "Токен для сброса пароля", required = true),
                    @Parameter(name = "newPassword", description = "Новый пароль пользователя", required = true)
            })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное удаление пользователя"),
            @ApiResponse(responseCode = "500", description = "Непредвиденная ошибка сервера")
    })
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
        passwordResetService.resetPassword(token, newPassword);
        return ResponseEntity.ok("Reset Password");
    }

    @Operation(
            summary = "Создание пользователя",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные пользователя",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserCreateRequest.class)
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное добавление пользователя"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "500", description = "Непредвиденная ошибка сервера")
    })
    @PostMapping("/register")
    public ResponseEntity<String> newUser(@Valid @RequestBody UserCreateRequest request) {
        User user = userService.addUser(request.getUsername(), request.getPassword(), request.getEmail());
        userActionLogService.logAction(user.getId(),
                "User was created with id: " + user.getId());
        userService.assignRoleToUser(user.getEmail(), roleService.getRoleByName("USER"));
        userActionLogService.logAction(user.getId(),
                "Role USER assigned to " + request.getUsername());
        return ResponseEntity.ok("New user added");
    }
}
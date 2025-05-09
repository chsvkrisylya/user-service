package habittracker.userservice.unit.test.service;

import habittracker.userservice.audit.UserActionLog;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.UserActionLogRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.impl.UserActionLogServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("dev")
class UserActionLogServiceUnitTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserActionLogRepository userActionLogRepository;

    @InjectMocks
    private UserActionLogServiceImpl userActionLogService;

    @Test
    void getUserActionLogFail() {
        assertThatThrownBy(() -> userActionLogService.logAction(10L, "testAction"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("User not found with id: 10");
    }

    @Test
    void getUserActionLogSuccess() {

        User user = new User();
        user.setId(10L);

        UserActionLog userActionLog = new UserActionLog();
        userActionLog.setActions(new HashMap<>());
        user.setUserActionLog(userActionLog);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userActionLogRepository.save(any(UserActionLog.class))).thenReturn(userActionLog);

        userActionLogService.logAction(10L, "testAction");

        assertThat(userActionLog.getActions().values())
                .containsExactly("testAction");
    }
}

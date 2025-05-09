package habittracker.userservice.integration;

import habittracker.userservice.UserServiceApplication;
import habittracker.userservice.audit.UserActionLog;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.UserActionLogRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.UserService;
import habittracker.userservice.service.impl.UserActionLogServiceImpl;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

@SpringBootTest(classes = UserServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
class UserActionLogServiceImplIntegrationTest {

    @Autowired
    private UserActionLogRepository userActionLogRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserActionLogServiceImpl userActionLogService;
    @Autowired
    UserService userService;

    @BeforeAll // подгружаем переменную среду перед каждым тестом
    static void loadEnv() {
        String dotenvPath = System.getProperty("user.dir");

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("${TASK_SERVICE_DB_NAME_POSTGRES}")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
    }

    @BeforeEach
    void cleanBefore() {
        userActionLogRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testLogAction() {

        User userTest = userService.addUser("testUsername", "testPassword", "emailTest@mail.com");

        userActionLogService.logAction(userTest.getId(), "Test");

        User updatedUser = userRepository.findById(userTest.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        assertThat(updatedUser.getUserActionLog()).isNotNull();

        UserActionLog actionLog = updatedUser.getUserActionLog();

        assertThat(actionLog.getActions()).isNotEmpty();
        LocalDateTime key = actionLog.getActions().keySet().iterator().next();
        assertThat(actionLog.getActions()).containsEntry(key, "Test");
    }

    @Test
    void logActionThrowEntityNotFoundException() {

        Long id = 999L;

        assertThatThrownBy(() -> userActionLogService.logAction(id, "Test"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("User not found with id: " + id);
    }
}

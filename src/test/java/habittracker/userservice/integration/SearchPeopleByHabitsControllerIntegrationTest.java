package habittracker.userservice.integration;

import habittracker.userservice.UserServiceApplication;
import habittracker.userservice.dto.habit.UsersByHabitsDto;
import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.RoleRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.HabitIntegrationService;

import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.security.test.context.support.WithMockUser;

import java.io.File;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = UserServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
@AutoConfigureMockMvc
public class SearchPeopleByHabitsControllerIntegrationTest {

    static {
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375");
        System.setProperty("testcontainers.docker.client.strategy",
                "org.testcontainers.dockerclient.EnvironmentAndSystemPropertyClientProviderStrategy");
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "debug");

        // Инициализация DockerClient
        DockerClientFactory.instance().client();
    }

    @Container
    public static PostgreSQLContainer<?> userServiceDbContainer = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("test")
            .withUsername("test")
            .withPassword("test")
            .withStartupTimeout(Duration.ofSeconds(120));

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @DynamicPropertySource
    static void registerPgProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.user-service-db.url", userServiceDbContainer::getJdbcUrl);
        registry.add("spring.datasource.user-service-db.username", userServiceDbContainer::getUsername);
        registry.add("spring.datasource.user-service-db.password", userServiceDbContainer::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HabitIntegrationService habitIntegrationService;

    private static final String SEARCH_PEOPLE_URL = "/search_people/{id}";

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = new Role();
        role.setName("TEST_ROLE");
        role = roleRepository.save(role);

        User testUser1 = createTestUser("testuser1", "test1@example.com", role);
        User testUser2 = createTestUser("testuser2", "test2@example.com", role);
        User testUser3 = createTestUser("testuser3", "test3@example.com", role);

        System.out.println("Test users saved: " + testUser1.getUsername()
                + ", " + testUser2.getUsername()
                + ", " + testUser3.getUsername());
    }

    private User createTestUser(String username, String email, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("password");
        user.setEmail(email);
        user.setRoles(Set.of(role));
        return userRepository.save(user);
    }

    @WithMockUser(roles = "USER")
    @Test
    @DisplayName("SearchPeopleByHabitsController: Get Users By Habit Id Successfully")
    void getUsersByHabitIdSuccessfully() throws Exception {
        // Given
        Long habitId = 1L;
        List<User> users = userRepository.findAll();

        List<UsersByHabitsDto> usersByHabitsDtos = Arrays.asList(
                new UsersByHabitsDto(users.get(0).getId(), users.get(0).getUsername()),
                new UsersByHabitsDto(users.get(1).getId(), users.get(1).getUsername())
        );

        // When
        when(habitIntegrationService.getUsersByHabitId(habitId)).thenReturn(usersByHabitsDtos);

        // Then
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get(SEARCH_PEOPLE_URL, habitId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // AssertJ проверки вместо JUnit
        String responseContent = result.getResponse().getContentAsString();
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(responseContent)
            .contains(users.get(0).getUsername())
            .contains(users.get(1).getUsername());
    }

    @WithMockUser(roles = "USER")
    @Test
    @DisplayName("SearchPeopleByHabitsController: Get Users By Habit Id Not Found")
    void getUsersByHabitIdNotFound() throws Exception {
        // Given
        Long habitId = 999L;

        // When
        when(habitIntegrationService.getUsersByHabitId(habitId)).thenReturn(List.of());

        // Then
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get(SEARCH_PEOPLE_URL, habitId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // AssertJ проверки вместо JUnit
        assertThat(result.getResponse().getStatus()).isEqualTo(404);
    }
}
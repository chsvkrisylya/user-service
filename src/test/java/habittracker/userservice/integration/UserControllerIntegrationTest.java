package habittracker.userservice.integration;

import habittracker.userservice.UserServiceApplication;
import habittracker.userservice.audit.UserActionLog;
import habittracker.userservice.controller.UserController;
import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import habittracker.userservice.model.UserAvatar;
import habittracker.userservice.repository.RoleRepository;
import habittracker.userservice.repository.UserActionLogRepository;
import habittracker.userservice.repository.UserAvatarRepository;
import habittracker.userservice.repository.UserRepository;

import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.MongoDBContainer;

import java.io.File;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = UserServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
@AutoConfigureMockMvc

public class UserControllerIntegrationTest {

    static {
        // Устанавливаем TCP-подключение к Docker
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375");
        System.setProperty("testcontainers.docker.client.strategy",
                "org.testcontainers.dockerclient.EnvironmentAndSystemPropertyClientProviderStrategy");
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "debug"); // Включаем подробные логи

        // Инициализация DockerClient
        DockerClientFactory.instance().client();
    }

    @Container
    public static PostgreSQLContainer<?> userServiceDbContainer = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("test")
            .withUsername("test")
            .withPassword("test");

    @Container
    public static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:4.4")
            .withExposedPorts(27017)
            .withStartupTimeout(Duration.ofSeconds(120));

    @BeforeAll // подгружаем переменную среду перед каждым тестом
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
        // Настройка для базы данных
        registry.add("spring.datasource.user-service-db.url", userServiceDbContainer::getJdbcUrl);
        registry.add("spring.datasource.user-service-db.username", userServiceDbContainer::getUsername);
        registry.add("spring.datasource.user-service-db.password", userServiceDbContainer::getPassword);

        // Настройка для MongoDB
        registry.add("spring.data.mongodb.uri", () -> {
            Integer mongoPort = mongoDBContainer.getMappedPort(27017);
            return String.format("mongodb://localhost:%d/test", mongoPort);
        });
    }

    @Autowired
    private UserController controller;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserActionLogRepository userActionLogRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserAvatarRepository userAvatarRepository;

    @Autowired
    private MockMvc mockMvc;

    private static final String UPLOAD_AVATAR_URL = "/profile/avatar/testuser";
    private static final String UPDATE_PROFILE_URL = "/profile/update";

    @BeforeEach
    void setup() {

        userActionLogRepository.deleteAll();
        userAvatarRepository.deleteAll();
        roleRepository.deleteAll();
        userRepository.deleteAll();

        Role role = new Role();
        role.setName("TEST_ROLE");
        role = roleRepository.save(role);

        User testUser = new User();
        testUser.setUsername("testuser");
        testUser.setPassword("password");
        testUser.setEmail("test@example.com");
        testUser.setRoles(Set.of(role));

        testUser = userRepository.save(testUser);

        UserActionLog userActionLog = new UserActionLog();
        userActionLog.setUser(testUser);

        Map<LocalDateTime, String> actions = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        actions.put(now, "User logged in");
        actions.put(now.plusMinutes(5), "User updated profile");
        userActionLog.setActions(actions);

        userActionLogRepository.save(userActionLog);

        System.out.println("User saved: " + testUser.getUsername());
    }

    // Проверяем, что пользователь существует в репозитории
    // Проверяем, что ответ не null и статус ответа OK
    // Проверяем, что аватар пользователя сохранен в репозитории
    @Test
    @DisplayName("UserController Integration Test: Upload Avatar Successfully")
    void uploadAvatarSuccess() throws Exception {
        String username = "testuser";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "avatar.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content".getBytes()
        );

        User testUser = userRepository.findByName(username);
        assertThat(testUser).isNotNull();

        Principal principal = Mockito.mock(Principal.class);

        when(principal.getName()).thenReturn(username);

        ResponseEntity response = controller.uploadAvatar(username, file, principal);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        UserAvatar userAvatar = userAvatarRepository.findByUserId(testUser.getId());
        assertThat(userAvatar).isNotNull();
    }

    // Тест для случая, когда пользователь не авторизован для загрузки аватара
    @Test
    @DisplayName("UserController Integration Test: Upload Avatar Unauthorized")
    void uploadAvatarUnauthorized() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "avatar.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content".getBytes()
        );

        mockMvc.perform(MockMvcRequestBuilders.multipart(UPLOAD_AVATAR_URL).file(file))
                .andExpect(status().isUnauthorized());
    }

    // Тест для успешного обновления профиля и проверка
    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("UserController Integration Test: Update Profile Successfully")
    void updateProfileSuccess() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put(UPDATE_PROFILE_URL)
                        .param("name", "New Name")
                        .param("address", "New Address"))
                .andExpect(status().isOk())
                .andExpect(content().string("User updated successfully"));

        User updatedUser = userRepository.findByName("testuser");
        assertThat(updatedUser.getName()).isEqualTo("New Name");
        assertThat(updatedUser.getAddress()).isEqualTo("New Address");
    }


    // Тест для случая, когда пользователь не авторизован для обновления профиля
    @Test
    @DisplayName("UserController Integration Test: Update Profile Unauthorized")
    void updateProfileUnauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put(UPDATE_PROFILE_URL)
                        .param("name", "New Name")
                        .param("address", "New Address"))
                .andExpect(status().isUnauthorized());
    }

    // Тест для случая, когда параметры профиля отсутствуют
    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("UserController Integration Test: Update Profile Missing Parameters")
    void updateProfileMissingParameters() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put(UPDATE_PROFILE_URL)
                        .param("name", "New Name"))
                .andExpect(status().isBadRequest());
    }

    // Тест для случая, когда параметры профиля неверные
    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("UserController Integration Test: Update Profile Invalid Parameters")
    void updateProfileInvalidParameters() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put(UPDATE_PROFILE_URL)
                        .param("name", "")
                        .param("address", "New Address"))
                .andExpect(status().isBadRequest());
    }

    // Тест для случая, когда загружается аватар неверного типа файла
    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("UserController Integration Test: Upload Invalid Avatar FileType")
    void uploadInvalidAvatarFileType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "test data".getBytes()
        );

        mockMvc.perform(MockMvcRequestBuilders.multipart(UPLOAD_AVATAR_URL).file(file))
                .andExpect(status().isBadRequest());
    }

}

package habittracker.userservice.integration;

import habittracker.userservice.UserServiceApplication;
import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.RoleRepository;
import habittracker.userservice.repository.UserActionLogRepository;
import habittracker.userservice.repository.UserRepository;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest (classes = UserServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
@AutoConfigureMockMvc

public class AdminControllerIntegrationTest {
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
    private MockMvc mockMvc;

    @Autowired
    private UserActionLogRepository userActionLogRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository; // Репозиторий нужен для получения данных

    @BeforeEach
    void prepareData() {
        // Очищаем предыдущие данные
        userActionLogRepository.deleteAll();

        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Создаем роль
        Role role = new Role();
        role.setName("ADMIN");
        role = roleRepository.save(role);

        // Создаем пользователя с именем "admin"
        User adminUser = new User();
        adminUser.setUsername("admin"); // Это имя пользователя, которое получит Principal
        adminUser.setPassword("password");
        adminUser.setEmail("admin@example.com");
        adminUser.setRoles(Set.of(role));
        userRepository.save(adminUser);

        Role testrole = new Role();
        testrole.setName("TEST_ROLE");
        testrole = roleRepository.save(testrole);

        // Создаем второго пользователя для удаления, блокировки
        User targetUser = new User();
        targetUser.setUsername("targetUser");
        targetUser.setPassword("password");
        targetUser.setEmail("target@example.com");
        targetUser.setRoles(Set.of(testrole));
        userRepository.save(targetUser);
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"}, username = "admin")
        // Зафиксировали имя пользователя
    void testDeleteUser() throws Exception {
        // Создали пользователя для удаления
        User targetUser = userRepository.findByName("targetUser");
        targetUser.setEnabled(true);
        userRepository.save(targetUser); // сохраняем изменения

        // Отправляем DELETE-запрос
        MockHttpServletRequestBuilder request = delete("/admin/users/{id}", targetUser.getId());

        // Выполняем запрос и проверяем успешность
        mockMvc.perform(request)
                .andExpect(status().isOk()) // Ожидаем статус 200
                .andExpect(content().string(containsString("User deleted"))) // Проверяем содержание ответа
                .andDo(print());

        // Проверяем, что пользователь удалён
        Optional<User> deletedUser = userRepository.findById(targetUser.getId());
        assertThat(deletedUser).isEmpty(); // Пользователь больше не существует
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"}, username = "admin")
    void testBlockUser() throws Exception {
        // Создаем пользователя
        User targetUser = userRepository.findByName("targetUser");
        targetUser.setEnabled(true);
        userRepository.save(targetUser); // Изначально пользователь активный

        // Отправляем POST-запрос на блокировку пользователя
        MockHttpServletRequestBuilder request = post("/admin/block-user/{id}", targetUser.getId());

        // Выполняем запрос и проверяем успешность
        mockMvc.perform(request)
                .andExpect(status().isOk()) // Ожидаем статус 200
                .andExpect(content().string(containsString("User blocked"))) // Проверяем содержание ответа
                .andDo(print());

        // Проверяем, что пользователь заблокирован
        Optional<User> blockedUser = userRepository.findById(targetUser.getId());
        assertThat(blockedUser).isPresent(); // Пользователь найден
        assertThat(blockedUser.get()).extracting(User::isAccountNonLocked).isEqualTo(false);
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"}, username = "admin")
    void testUnblockUser() throws Exception {
        // Получаем пользователя для разблокировки
        User targetUser = userRepository.findByName("targetUser");

        // Заблокируем пользователя заранее
        targetUser.setAccountNonLocked(false); // блокируем пользователя
        userRepository.save(targetUser); // сохраняем изменения

        // Отправляем POST-запрос на разблокировку пользователя
        MockHttpServletRequestBuilder request = post("/admin/unblock-user/{id}", targetUser.getId());

        // Выполняем запрос и проверяем успешность
        mockMvc.perform(request)
                .andExpect(status().isOk()) // Ожидаем статус 200
                .andExpect(content().string(containsString("User unblocked"))) // Проверяем содержание ответа
                .andDo(print());

        // Проверяем, что пользователь разблокирован
        Optional<User> unblockedUser = userRepository.findById(targetUser.getId());
        assertThat(unblockedUser).isPresent(); // Пользователь найден
        assertThat(unblockedUser.get()).extracting(User::isAccountNonLocked).isEqualTo(true);
    }
}
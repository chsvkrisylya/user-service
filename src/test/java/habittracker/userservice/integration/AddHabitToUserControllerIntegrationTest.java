package habittracker.userservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.userservice.dto.habit.RequestFromUserServiceDto;
import habittracker.userservice.repository.RoleRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.HabitIntegrationService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Настройка Spring Boot теста с Testcontainers и моками
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = {
        "habit-service.ribbon.listOfServers=localhost:8081",
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false"
})
public class AddHabitToUserControllerIntegrationTest {

    // Контейнер PostgreSQL для интеграционных тестов
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("test_db")
            .withUsername("test_user")
            .withPassword("test_pass");

    // Переопределяем параметры подключения к БД для теста
    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.liquibase.url", postgres::getJdbcUrl);
        registry.add("spring.liquibase.user", postgres::getUsername);
        registry.add("spring.liquibase.password", postgres::getPassword);
        registry.add("spring.datasource.user-service-db.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.user-service-db.username", postgres::getUsername);
        registry.add("spring.datasource.user-service-db.password", postgres::getPassword);
        registry.add("spring.datasource.app-metrics-db.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.app-metrics-db.username", postgres::getUsername);
        registry.add("spring.datasource.app-metrics-db.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @MockBean
    private HabitIntegrationService habitIntegrationService;

    // Загружаем переменные окружения из .env.local
    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();
        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    // Конфигурация для подмены KafkaTemplate на мок
    @TestConfiguration
    static class KafkaMockConfig {
        @Bean
        @Primary
        public KafkaTemplate<?, ?> kafkaTemplate() {
            return org.mockito.Mockito.mock(KafkaTemplate.class);
        }
    }

    // Тест: успешное добавление привычки пользователю
    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldAddHabitToUser() throws Exception {
        RequestFromUserServiceDto request = new RequestFromUserServiceDto();
        request.setHabitId(100L);
        request.setUserId(1L);

        RequestFromUserServiceDto response = new RequestFromUserServiceDto();
        response.setHabitId(100L);
        response.setUserId(1L);

        when(habitIntegrationService.addHabitToUser(anyLong(), anyLong())).thenReturn(response);

        mockMvc.perform(post("/habits_by_user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.habitId").value(100L))
                .andExpect(jsonPath("$.userId").value(1L));
    }

    // Тест: неверный тип данных в JSON — ожидается ошибка 400
    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturnBadRequestForInvalidJsonType() throws Exception {
        String invalidJson = "{\"habitId\":\"string\",\"userId\":2}";

        mockMvc.perform(post("/habits_by_user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}

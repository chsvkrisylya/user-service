package habittracker.userservice.integration;

import habittracker.userservice.UserServiceApplication;
import habittracker.userservice.client.UserFeignClient;
import habittracker.userservice.controller.UserHabitController;
import habittracker.userservice.dto.habit.HabitCategoryDto;
import habittracker.userservice.dto.habit.HabitDto;
import habittracker.userservice.dto.habit.HabitEntityProjectionDto;
import habittracker.userservice.dto.habit.HabitStatusDto;
import habittracker.userservice.dto.habit.request.HabitFilterRequestDto;
import habittracker.userservice.dto.habit.response.CreationHabitResponse;
import habittracker.userservice.dto.habit.response.ProgressionHabitResponse;
import habittracker.userservice.dto.habit.response.ReminderHabitResponse;
import habittracker.userservice.dto.habit.response.GetByIdHabitResponse;
import habittracker.userservice.dto.habit.response.GetAllHabitsResponse;
import habittracker.userservice.dto.habit.response.UpdateFullHabitResponse;
import habittracker.userservice.dto.habit.response.FilterHabitsResponse;
import habittracker.userservice.mapper.UserHabitMapper;
import habittracker.userservice.service.HabitIntegrationService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.util.UriComponentsBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static habittracker.userservice.utils.HabitIntegrationConstants.PROGRESSION_SUCCESS_HABIT_DESCRIPTION;
import static habittracker.userservice.utils.HabitIntegrationConstants.REMINDER_SUCCESS_HABIT_DESCRIPTION;
import static habittracker.userservice.utils.HabitIntegrationConstants.GET_BY_ID_SUCCESS_HABIT_DESCRIPTION;
import static habittracker.userservice.utils.HabitIntegrationConstants.GET_ALL_HABITS_SUCCESS_DESCRIPTION;
import static habittracker.userservice.utils.HabitIntegrationConstants.UPDATE_ALL_HABITS_SUCCESS_DESCRIPTION;
import static habittracker.userservice.utils.HabitIntegrationConstants.FILTER_HABITS_SUCCESS_DESCRIPTION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@Testcontainers
@SpringBootTest(classes = UserServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class UserHabitControllerIntegrationTest {

    private static final String HABIT_INTEGRATION_URL = "/api/habit-integration";

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("user-service-db")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
    }

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @Autowired
    private UserHabitController userHabitController;

    @Autowired
    private HabitIntegrationService habitIntegrationService;

    @Autowired
    private UserHabitMapper userHabitMapper;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private UserFeignClient userFeignClient;

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        HabitEntityProjectionDto mockedHabit = new HabitEntityProjectionDto();
        mockedHabit.setId(1L);
        mockedHabit.setName("Drink water");
        mockedHabit.setDescription("Drink 2 liters of water daily");
        when(userFeignClient.createHabit(any(HabitDto.class))).thenReturn(ResponseEntity.ok(mockedHabit));
    }

    @Test
    void testDependenciesAreInjected() {
        assertThat(userHabitController).isNotNull();
        assertThat(habitIntegrationService).isNotNull();
        assertThat(userHabitMapper).isNotNull();
    }

    @Test
    void givenValidHabitDtoWhenCreateHabitThenReturnsCreatedHabitWithStatus201() {
        HabitDto habitDto = createValidHabitDto();
        HabitEntityProjectionDto mockedHabit = new HabitEntityProjectionDto();
        mockedHabit.setId(1L);
        mockedHabit.setName("Drink water");
        mockedHabit.setDescription("Drink 2 liters of water daily");
        when(userFeignClient.createHabit(any(HabitDto.class)))
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED).body(mockedHabit));

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL;
        HttpEntity<HabitDto> request = new HttpEntity<>(habitDto, createJsonHeaders());

        ResponseEntity<CreationHabitResponse> response = restTemplate.postForEntity(url,
                request, CreationHabitResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        CreationHabitResponse createdHabit = response.getBody();
        assertThat(createdHabit.getHabitName()).isEqualTo("Drink water");
        assertThat(createdHabit.getStatus().getDescription()).isEqualTo("Привычка успешно создана");
        assertThat(createdHabit.getStatus().getCode()).isEqualTo(HttpStatus.CREATED.value());
    }

    @Test
    void givenInvalidHabitDtoWhenCreateHabitThenReturnsBadRequest() {
        HabitDto invalidHabitDto = createValidHabitDto();
        invalidHabitDto.setName("");

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL;
        HttpEntity<HabitDto> request = new HttpEntity<>(invalidHabitDto, createJsonHeaders());

        ResponseEntity<CreationHabitResponse> response = restTemplate.postForEntity(url,
                request, CreationHabitResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void givenValidHabitIdWhenGetHabitProgressThenReturnsProgressWithStatus200() {
        Long habitId = 1L;
        Double mockedProgress = 50.0;
        when(userFeignClient.getHabitProgress(habitId)).thenReturn(ResponseEntity.ok(mockedProgress));

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/" + habitId + "/progress";

        ResponseEntity<ProgressionHabitResponse> response = restTemplate.getForEntity(url,
                ProgressionHabitResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        ProgressionHabitResponse progression = response.getBody();
        assertThat(progression.getProgress()).isEqualTo(mockedProgress);
        assertThat(progression.getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(progression.getStatus().getDescription()).isEqualTo(PROGRESSION_SUCCESS_HABIT_DESCRIPTION);
    }

    @Test
    void givenValidHabitIdWhenCheckReminderThenReturnsReminderStatusWithStatus200() {
        Long habitId = 1L;
        Boolean needsReminder = true;
        when(userFeignClient.checkReminder(habitId)).thenReturn(ResponseEntity.ok(needsReminder));

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/" + habitId + "/reminder";
        ResponseEntity<ReminderHabitResponse> response = restTemplate.getForEntity(url, ReminderHabitResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        ReminderHabitResponse reminder = response.getBody();
        assertThat(reminder.getNeedsReminder()).isEqualTo(needsReminder);
        assertThat(reminder.getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(reminder.getStatus().getDescription()).isEqualTo(REMINDER_SUCCESS_HABIT_DESCRIPTION);
    }

    @Test
    void givenValidHabitIdWhenGetHabitByIdThenReturnsHabitWithStatus200() {
        Long habitId = 1L;
        HabitDto mockedHabit = createValidHabitDto();
        mockedHabit.setId(habitId);
        when(userFeignClient.getHabitById(habitId)).thenReturn(ResponseEntity.ok(mockedHabit));

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/" + habitId;

        ResponseEntity<GetByIdHabitResponse> response = restTemplate.getForEntity(url, GetByIdHabitResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        GetByIdHabitResponse habitResponse = response.getBody();
        assertThat(habitResponse.getHabit().getId()).isEqualTo(habitId);
        assertThat(habitResponse.getHabit().getName()).isEqualTo("Drink water");
        assertThat(habitResponse.getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(habitResponse.getStatus().getDescription()).isEqualTo(GET_BY_ID_SUCCESS_HABIT_DESCRIPTION);
    }

    @Test
    void whenGetAllHabitsThenReturnsHabitsListWithStatus200() {
        HabitDto habit1 = createValidHabitDto();
        habit1.setId(1L);
        HabitDto habit2 = createValidHabitDto();
        habit2.setId(2L);
        habit2.setName("Exercise");
        List<HabitDto> mockedHabits = List.of(habit1, habit2);
        when(userFeignClient.getAllHabits()).thenReturn(ResponseEntity.ok(mockedHabits));

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL;

        ResponseEntity<List<GetAllHabitsResponse>> response = restTemplate.exchange(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<List<GetAllHabitsResponse>>() {
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<GetAllHabitsResponse> habitsResponse = response.getBody();
        assertThat(habitsResponse).hasSize(2);
        assertThat(habitsResponse.get(0).getName()).isEqualTo("Drink water");
        assertThat(habitsResponse.get(1).getName()).isEqualTo("Exercise");
        assertThat(habitsResponse.get(0).getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(habitsResponse.get(0).getStatus().getDescription()).isEqualTo(GET_ALL_HABITS_SUCCESS_DESCRIPTION);
    }

    @Test
    void whenGetAllHabitsWithNoHabitsThenReturnsEmptyListWithStatus200() {
        when(userFeignClient.getAllHabits()).thenReturn(ResponseEntity.ok(Collections.emptyList()));

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL;

        ResponseEntity<List<GetAllHabitsResponse>> response = restTemplate.exchange(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<List<GetAllHabitsResponse>>() {
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void givenValidHabitIdAndHabitDtoWhenUpdateHabitThenReturnsUpdatedHabitWithStatus200() {
        Long habitId = 1L;
        HabitDto updatedHabit = createValidHabitDto();
        updatedHabit.setName("Updated habit");
        when(userFeignClient.updateHabit(eq(habitId), any(HabitDto.class))).thenReturn(ResponseEntity.ok(updatedHabit));

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/" + habitId;
        HttpEntity<HabitDto> request = new HttpEntity<>(updatedHabit, createJsonHeaders());

        ResponseEntity<UpdateFullHabitResponse> response = restTemplate.exchange(
                url, HttpMethod.PUT, request, UpdateFullHabitResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        UpdateFullHabitResponse updatedResponse = response.getBody();
        assertThat(updatedResponse.getHabitName()).isEqualTo("Updated habit");
        assertThat(updatedResponse.getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(updatedResponse.getStatus().getDescription()).isEqualTo(UPDATE_ALL_HABITS_SUCCESS_DESCRIPTION);
    }

    @Test
    void givenInvalidHabitIdWhenUpdateHabitThenReturnsOkWithNullFields() {
        Long habitId = 999L;
        HabitDto updatedHabit = createValidHabitDto();
        when(userFeignClient.updateHabit(eq(habitId), any(HabitDto.class)))
                .thenReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).build());

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/" + habitId;
        HttpEntity<HabitDto> request = new HttpEntity<>(updatedHabit, createJsonHeaders());

        ResponseEntity<UpdateFullHabitResponse> response = restTemplate.exchange(
                url, HttpMethod.PUT, request, UpdateFullHabitResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        if (response.getBody() != null) {
            assertThat(response.getBody().getHabitName()).isNull();
            assertThat(response.getBody().getStatus()).isNotNull();
            assertThat(response.getBody().getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        }
    }

    @Test
    void givenValidHabitIdWhenDeleteHabitThenReturnsStatus204() {
        Long habitId = 1L;
        when(userFeignClient.deleteHabits(habitId)).thenReturn(ResponseEntity.noContent().build());

        String url = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/" + habitId;

        ResponseEntity<Void> response = restTemplate.exchange(
                url, HttpMethod.DELETE, null, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void givenFilterRequestWhenGetFilterHabitsThenReturnsFilteredHabitsWithStatus200() {
        HabitFilterRequestDto filterRequest = new HabitFilterRequestDto();
        HabitEntityProjectionDto habit1 = new HabitEntityProjectionDto();
        habit1.setId(1L);
        habit1.setName("Drink water");
        HabitEntityProjectionDto habit2 = new HabitEntityProjectionDto();
        habit2.setId(2L);
        habit2.setName("Exercise");
        Page<HabitEntityProjectionDto> mockedPage = new PageImpl<>(List.of(habit1, habit2));
        when(userFeignClient.getFilterHabits(any(HabitFilterRequestDto.class)))
                .thenReturn(ResponseEntity.ok(mockedPage));

        String baseUrl = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/filter";
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("page", 0)
                .queryParam("size", 10)
                .toUriString();

        ResponseEntity<FilterHabitsResponse> response = restTemplate.getForEntity(url, FilterHabitsResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        FilterHabitsResponse filterResponse = response.getBody();
        assertThat(filterResponse.getHabits()).hasSize(2);
        assertThat(filterResponse.getHabits().get(0).getName()).isEqualTo("Drink water");
        assertThat(filterResponse.getHabits().get(1).getName()).isEqualTo("Exercise");
        assertThat(filterResponse.getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(filterResponse.getStatus().getDescription()).isEqualTo(FILTER_HABITS_SUCCESS_DESCRIPTION);
    }

    @Test
    void givenFilterRequestWithNoResultsWhenGetFilterHabitsThenReturnsEmptyListWithStatus200() {
        HabitFilterRequestDto filterRequest = new HabitFilterRequestDto();
        Page<HabitEntityProjectionDto> emptyPage = new PageImpl<>(Collections.emptyList());
        when(userFeignClient.getFilterHabits(any(HabitFilterRequestDto.class)))
                .thenReturn(ResponseEntity.ok(emptyPage));

        String baseUrl = "http://localhost:" + port + HABIT_INTEGRATION_URL + "/filter";
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("page", 0)
                .queryParam("size", 10)
                .toUriString();

        ResponseEntity<FilterHabitsResponse> response = restTemplate.getForEntity(url, FilterHabitsResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        FilterHabitsResponse filterResponse = response.getBody();
        assertThat(filterResponse.getHabits()).isEmpty();
        assertThat(filterResponse.getStatus().getCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(filterResponse.getStatus().getDescription()).isEqualTo(FILTER_HABITS_SUCCESS_DESCRIPTION);
    }

    private HabitDto createValidHabitDto() {
        HabitCategoryDto category = new HabitCategoryDto();
        category.setId(1L);
        category.setName("Health");
        category.setDescription("Habits related to health and wellness");
        category.setHabits(Collections.emptyList());

        HabitDto habitDto = new HabitDto();
        habitDto.setName("Drink water");
        habitDto.setDescription("Drink 2 liters of water daily");
        habitDto.setStartDate(LocalDate.now().plusDays(1));
        habitDto.setEndDate(LocalDate.now().plusDays(30));
        habitDto.setStatus(HabitStatusDto.ACTIVE);
        habitDto.setProgress(0.0);
        habitDto.setHabitCategory(category);
        return habitDto;
    }

    private HttpHeaders createJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}

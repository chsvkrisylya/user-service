package habittracker.userservice.unit.test.controller;

import habittracker.userservice.controller.UserHabitController;
import habittracker.userservice.dto.habit.HabitCategoryDto;
import habittracker.userservice.dto.habit.HabitDto;
import habittracker.userservice.dto.habit.HabitEntityProjectionDto;
import habittracker.userservice.dto.habit.HabitStatusDto;
import habittracker.userservice.dto.habit.request.HabitFilterRequestDto;
import habittracker.userservice.dto.habit.response.CreationHabitResponse;
import habittracker.userservice.dto.habit.response.DeleteHabitResponse;
import habittracker.userservice.dto.habit.response.FilterHabitsResponse;
import habittracker.userservice.dto.habit.response.GetAllHabitsResponse;
import habittracker.userservice.dto.habit.response.GetByIdHabitResponse;
import habittracker.userservice.dto.habit.response.HabitResponseStatus;
import habittracker.userservice.dto.habit.response.ProgressionHabitResponse;
import habittracker.userservice.dto.habit.response.ReminderHabitResponse;
import habittracker.userservice.dto.habit.response.UpdateFullHabitResponse;
import habittracker.userservice.dto.habit.response.UpdatedHabitResponse;
import habittracker.userservice.mapper.UserHabitMapper;
import habittracker.userservice.service.HabitIntegrationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserHabitControllerUnitTest {

    @InjectMocks
    private UserHabitController controller;

    @Mock
    private HabitIntegrationService service;

    @Mock
    private UserHabitMapper mapper;

    @Test
    @DisplayName("Create a new habit")
    void shouldCreateHabit() {

        HabitDto habitDto = createHabitDto();
        HabitEntityProjectionDto createdHabit = createHabitEntityProjectionDto();
        CreationHabitResponse responseBody = createResponseBody();

        when(service.createHabit(habitDto)).thenReturn(createdHabit);
        when(mapper.mapHabitDtoToProjectionDto(createdHabit)).thenReturn(habitDto);
        when(mapper.mapToCreationHabitResponse(habitDto)).thenReturn(responseBody);

        ResponseEntity<CreationHabitResponse> result = controller.createHabit(habitDto);

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().getStatus()).isEqualTo(responseBody.getStatus());
                    assertThat(response.getBody().getHabitName()).isEqualTo(responseBody.getHabitName());
                });

        verify(service).createHabit(habitDto);
        verify(mapper).mapHabitDtoToProjectionDto(createdHabit);
        verify(mapper).mapToCreationHabitResponse(habitDto);

    }

    @Test
    @DisplayName("Get habit progress")
    void shouldGetHabitProgress() {

        Long testHabitId = 1L;
        Double testHabitProgress = 3.3;
        ProgressionHabitResponse testResponse = new ProgressionHabitResponse();
        testResponse.setProgress(testHabitProgress);
        testResponse.setStatus(new HabitResponseStatus(33, "testDescription"));

        when(service.getHabitProgress(testHabitId)).thenReturn(testHabitProgress);
        when(mapper.mapToProgressionHabitResponse(testHabitProgress)).thenReturn(testResponse);

        ResponseEntity<ProgressionHabitResponse> result = controller.getHabitProgress(testHabitId);

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().getProgress()).isEqualTo(testResponse.getProgress());
                    assertThat(response.getBody().getStatus()).isEqualTo(testResponse.getStatus());
                });

        verify(service).getHabitProgress(testHabitId);
        verify(mapper).mapToProgressionHabitResponse(testHabitProgress);

    }

    @Test
    @DisplayName("Update habit progress")
    void shouldUpdateHabitProgress() {

        Long testHabitId = 1L;
        HabitDto habitDto = createHabitDto();
        UpdatedHabitResponse testResponse = new UpdatedHabitResponse();
        testResponse.setProgress(5.0);
        testResponse.setHabitName("testHabitName");
        testResponse.setStatus(new HabitResponseStatus(1, "testDescription"));

        when(service.updateHabitProgress(testHabitId)).thenReturn(habitDto);
        when(mapper.mapToUpdatedHabitResponse(habitDto)).thenReturn(testResponse);

        ResponseEntity<UpdatedHabitResponse> result = controller.updateHabitProgress(testHabitId);

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().getProgress()).isEqualTo(testResponse.getProgress());
                    assertThat(response.getBody().getStatus()).isEqualTo(testResponse.getStatus());
                });

        verify(service).updateHabitProgress(testHabitId);
        verify(mapper).mapToUpdatedHabitResponse(habitDto);

    }

    @Test
    @DisplayName("Check if reminder is needed")
    void shouldCheckReminder() {
        Long testHabitId = 1L;
        boolean testReminder = true;
        ReminderHabitResponse testResponse = new ReminderHabitResponse();

        when(service.checkReminder(testHabitId)).thenReturn(testReminder);
        when(mapper.mapToReminderHabitResponse(testReminder)).thenReturn(testResponse);

        ResponseEntity<ReminderHabitResponse> result = controller.checkReminder(testHabitId);

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().getStatus()).isEqualTo(testResponse.getStatus());
                    assertThat(response.getBody().getNeedsReminder()).isEqualTo(testResponse.getNeedsReminder());
                });

        verify(service).checkReminder(testHabitId);
        verify(mapper).mapToReminderHabitResponse(testReminder);

    }

    @Test
    @DisplayName("Get habit by ID")
    void shouldGetHabitById() {
        Long testHabitId = 1L;
        HabitDto testHabitDto = createHabitDto();
        GetByIdHabitResponse testResponse = new GetByIdHabitResponse();

        when(service.getHabitById(testHabitId)).thenReturn(testHabitDto);
        when(mapper.mapToGetByIdHabitResponse(testHabitDto)).thenReturn(testResponse);

        ResponseEntity<GetByIdHabitResponse> result = controller.getHabitById(testHabitId);

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().getStatus()).isEqualTo(testResponse.getStatus());
                    assertThat(response.getBody().getHabit()).isEqualTo(testResponse.getHabit());
                });

        verify(service).getHabitById(testHabitId);
        verify(mapper).mapToGetByIdHabitResponse(testHabitDto);

    }

    @Test
    @DisplayName("Get all habits")
    void shouldGetAllHabits() {
        List<HabitDto> testAllHabits = new ArrayList<>();
        testAllHabits.add(createHabitDto());
        GetAllHabitsResponse testResponse = new GetAllHabitsResponse();
        testResponse.setId(new Random().nextLong());
        List<GetAllHabitsResponse> testGetAllHabitsResponses = new ArrayList<>();
        testGetAllHabitsResponses.add(testResponse);

        when(service.getAllHabits()).thenReturn(testAllHabits);
        when(mapper.mapToGetAllHabitsResponseList(testAllHabits)).thenReturn(testGetAllHabitsResponses);

        ResponseEntity<List<GetAllHabitsResponse>> result = controller.getAllHabits();

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get(0)).isEqualTo(testResponse);
                });

        verify(service).getAllHabits();
        verify(mapper).mapToGetAllHabitsResponseList(testAllHabits);

    }

    @Test
    @DisplayName("Update habit")
    void shouldUpdateHabit() {
        Long testId = 3L;
        HabitDto testHabitDto = createHabitDto();
        HabitDto responseHabitDto = createHabitDto();
        UpdateFullHabitResponse testResponse = new UpdateFullHabitResponse();
        testResponse.setHabitName("testHabitName");

        when(service.updateHabit(testId, testHabitDto)).thenReturn(responseHabitDto);
        when(mapper.mapToUpdateFullHabitResponse(responseHabitDto)).thenReturn(testResponse);

        ResponseEntity<UpdateFullHabitResponse> result = controller.updateHabit(testId, testHabitDto);

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().getHabitName()).isEqualTo(testResponse.getHabitName());
                });

        verify(service).updateHabit(testId, testHabitDto);
        verify(mapper).mapToUpdateFullHabitResponse(responseHabitDto);

    }

    @Test
    @DisplayName("Delete habit")
    void shouldDeleteHabit() {
        Long testId = 3L;
        DeleteHabitResponse testResponse = new DeleteHabitResponse();
        testResponse.setHabitId(new Random().nextLong());

        when(mapper.mapToDeleteHabitResponse(testId)).thenReturn(testResponse);

        ResponseEntity<DeleteHabitResponse> result = controller.deleteHabit(testId);

        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().getHabitId()).isEqualTo(testResponse.getHabitId());
                });

        verify(service).deleteHabits(testId);
        verify(mapper).mapToDeleteHabitResponse(testId);

    }

    @Test
    @DisplayName("Filter habits")
    void shouldGetFilterHabits() {
        HabitFilterRequestDto habitFilterRequestDtoTest = new HabitFilterRequestDto();
        HabitEntityProjectionDto habitEntityProjectionDtoTest = new HabitEntityProjectionDto();
        habitEntityProjectionDtoTest.setId(new Random().nextLong());
        Page<HabitEntityProjectionDto> habitPage = new PageImpl<>(List.of(habitEntityProjectionDtoTest));
        FilterHabitsResponse response = new FilterHabitsResponse();

        when(service.getFilterHabits(habitFilterRequestDtoTest)).thenReturn(habitPage);
        when(mapper.mapToFilterHabitsResponse(habitPage)).thenReturn(response);

        ResponseEntity<FilterHabitsResponse> result = controller.getFilterHabits(habitFilterRequestDtoTest);

        assertThat(result)
                .isNotNull()
                .satisfies(responseEntity -> {
                    assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(responseEntity.getBody()).isNotNull();
                    assertThat(responseEntity.getBody()).isEqualTo(response);
                });

        verify(service).getFilterHabits(habitFilterRequestDtoTest);
        verify(mapper).mapToFilterHabitsResponse(habitPage);

    }

    private HabitDto createHabitDto() {
        HabitDto habitDto = new HabitDto();
        habitDto.setId(new Random().nextLong());
        habitDto.setName("habitTest");
        habitDto.setDescription("habit for test");
        habitDto.setStartDate(LocalDate.now());
        habitDto.setEndDate(LocalDate.now());
        habitDto.setStatus(HabitStatusDto.ACTIVE);
        habitDto.setProgress(1.0);
        habitDto.setHabitCategory(new HabitCategoryDto());
        return habitDto;

    }

    private HabitEntityProjectionDto createHabitEntityProjectionDto() {
        HabitEntityProjectionDto createdHabit = new HabitEntityProjectionDto();
        createdHabit.setId(3L);
        createdHabit.setName("habitTest");
        createdHabit.setDescription("habit for test");
        createdHabit.setStartDate(LocalDate.now());
        createdHabit.setEndDate(LocalDate.now());
        createdHabit.setStatus(HabitStatusDto.ACTIVE);
        createdHabit.setProgress(1.0);
        createdHabit.setHabitCategory(new HabitCategoryDto());
        return createdHabit;

    }

    private CreationHabitResponse createResponseBody() {
        CreationHabitResponse responseBody = new CreationHabitResponse();
        responseBody.setHabitName("testHabitName");
        responseBody.setStatus(new HabitResponseStatus(1, "testStatus"));
        return responseBody;

    }
}

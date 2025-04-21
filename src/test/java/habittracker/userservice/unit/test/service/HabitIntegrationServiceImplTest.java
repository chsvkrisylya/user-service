package habittracker.userservice.unit.test.service;

import habittracker.userservice.client.UserFeignClient;
import habittracker.userservice.dto.habit.HabitDto;
import habittracker.userservice.dto.habit.HabitEntityProjectionDto;
import habittracker.userservice.dto.habit.RequestFromUserServiceDto;
import habittracker.userservice.dto.habit.UsersByHabitsDto;
import habittracker.userservice.dto.habit.request.HabitFilterRequestDto;
import habittracker.userservice.service.impl.HabitIntegrationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HabitIntegrationServiceImplTest {

    @Mock
    private UserFeignClient userFeignClient;

    @InjectMocks
    private HabitIntegrationServiceImpl habitIntegrationService;

    @Test
    void createHabitShouldReturnProjectionDto() {
        HabitDto habitDto = new HabitDto();
        HabitEntityProjectionDto projectionDto = new HabitEntityProjectionDto();
        when(userFeignClient.createHabit(habitDto))
                .thenReturn(ResponseEntity.ok(projectionDto));

        HabitEntityProjectionDto result = habitIntegrationService.createHabit(habitDto);

        assertThat(result).isEqualTo(projectionDto);
        verify(userFeignClient).createHabit(habitDto);
    }

    @Test
    void getHabitProgressShouldReturnDoubleValue() {
        Long habitId = 1L;
        Double expectedProgress = 0.85;
        when(userFeignClient.getHabitProgress(habitId))
                .thenReturn(ResponseEntity.ok(expectedProgress));

        Double result = habitIntegrationService.getHabitProgress(habitId);

        assertThat(result).isEqualTo(expectedProgress);
        verify(userFeignClient).getHabitProgress(habitId);
    }

    @Test
    void updateHabitProgressShouldReturnUpdatedHabit() {
        Long habitId = 1L;
        HabitDto expectedHabit = new HabitDto();
        when(userFeignClient.updateHabitProgress(habitId))
                .thenReturn(ResponseEntity.ok(expectedHabit));

        HabitDto result = habitIntegrationService.updateHabitProgress(habitId);

        assertThat(result).isEqualTo(expectedHabit);
        verify(userFeignClient).updateHabitProgress(habitId);
    }

    @Test
    void checkReminderShouldReturnTrue() {
        Long habitId = 1L;
        when(userFeignClient.checkReminder(habitId))
                .thenReturn(ResponseEntity.ok(true));

        Boolean result = habitIntegrationService.checkReminder(habitId);

        assertThat(result).isTrue();
        verify(userFeignClient).checkReminder(habitId);
    }

    @Test
    void getHabitByIdShouldReturnHabitDto() {
        Long id = 1L;
        HabitDto expectedHabit = new HabitDto();
        when(userFeignClient.getHabitById(id))
                .thenReturn(ResponseEntity.ok(expectedHabit));

        HabitDto result = habitIntegrationService.getHabitById(id);

        assertThat(result).isEqualTo(expectedHabit);
        verify(userFeignClient).getHabitById(id);
    }

    @Test
    void getAllHabitsShouldReturnList() {
        HabitDto habit = new HabitDto();
        List<HabitDto> expectedList = Collections.singletonList(habit);
        when(userFeignClient.getAllHabits())
                .thenReturn(ResponseEntity.ok(expectedList));

        List<HabitDto> result = habitIntegrationService.getAllHabits();

        assertThat(result)
                .hasSize(1)
                .containsExactly(habit);
        verify(userFeignClient).getAllHabits();
    }

    @Test
    void getAllHabitsShouldNull() {
        when(userFeignClient.getAllHabits())
                .thenReturn(null);

        List<HabitDto> result = habitIntegrationService.getAllHabits();

        assertThat(result).isEmpty();
        verify(userFeignClient).getAllHabits();
    }

    @Test
    void addHabitToUsershouldReturnDtowhenRequestSuccessful() {
        Long habitId = 1L;
        Long userId = 2L;
        RequestFromUserServiceDto expectedDto = new RequestFromUserServiceDto(habitId, userId);
        ResponseEntity<RequestFromUserServiceDto> response =
                new ResponseEntity<>(expectedDto, HttpStatus.OK);

        when(userFeignClient.addHabitToUser(any(RequestFromUserServiceDto.class)))
                .thenReturn(response);

        RequestFromUserServiceDto result = habitIntegrationService.addHabitToUser(habitId, userId);

        assertThat(result).isEqualTo(expectedDto);
    }

    @Test
    void updateHabitShouldReturnUpdatedDto() {
        Long id = 1L;
        HabitDto inputDto = new HabitDto();
        HabitDto expectedDto = new HabitDto();
        when(userFeignClient.updateHabit(id, inputDto))
                .thenReturn(ResponseEntity.ok(expectedDto));

        HabitDto result = habitIntegrationService.updateHabit(id, inputDto);

        assertThat(result).isEqualTo(expectedDto);
        verify(userFeignClient).updateHabit(id, inputDto);
    }

    @Test
    void deleteHabitsShouldCallFeignClient() {
        Long id = 1L;
        when(userFeignClient.deleteHabits(id))
                .thenReturn(ResponseEntity.ok().build());

        Void result = habitIntegrationService.deleteHabits(id);

        assertThat(result).isNull();
        verify(userFeignClient).deleteHabits(id);
    }

    @Test
    void getFilterHabitsShouldReturnPage() {
        HabitFilterRequestDto filterDto = new HabitFilterRequestDto();
        HabitEntityProjectionDto projection = new HabitEntityProjectionDto();
        Page<HabitEntityProjectionDto> expectedPage = new PageImpl<>(Collections.singletonList(projection));
        when(userFeignClient.getFilterHabits(filterDto))
                .thenReturn(ResponseEntity.ok(expectedPage));

        Page<HabitEntityProjectionDto> result = habitIntegrationService.getFilterHabits(filterDto);

        assertThat(result)
                .hasSize(1)
                .containsExactly(projection);
        verify(userFeignClient).getFilterHabits(filterDto);
    }

    @Test
    void getUsersByHabitIdShouldReturnUsersList() {
        Long id = 1L;
        UsersByHabitsDto userDto = new UsersByHabitsDto();
        List<UsersByHabitsDto> expectedList = Collections.singletonList(userDto);
        when(userFeignClient.getUsersByHabitId(id))
                .thenReturn(ResponseEntity.ok(expectedList));

        List<UsersByHabitsDto> result = habitIntegrationService.getUsersByHabitId(id);

        assertThat(result)
                .hasSize(1)
                .containsExactly(userDto);
        verify(userFeignClient).getUsersByHabitId(id);
    }

    @Test
    void getHabitByIdShouldReturnNullWhenResponseNull() {
        Long id = 1L;
        when(userFeignClient.getHabitById(id))
                .thenReturn(ResponseEntity.ok(null));

        HabitDto result = habitIntegrationService.getHabitById(id);

        assertThat(result).isNull();
    }

    @Test
    void getAllHabitsShouldReturnEmptyListWhenResponseNull() {
        when(userFeignClient.getAllHabits())
                .thenReturn(ResponseEntity.ok(null));

        List<HabitDto> result = habitIntegrationService.getAllHabits();

        assertThat(result).isEmpty();
    }
}
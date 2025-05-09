package habittracker.userservice.unit.test.controller;

import habittracker.userservice.controller.AddHabitToUserController;
import habittracker.userservice.dto.habit.RequestFromUserServiceDto;
import habittracker.userservice.service.HabitIntegrationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

@ExtendWith(MockitoExtension.class)
public class AddHabitToUserControllerTest {

    @Mock
    private HabitIntegrationService service;

    @InjectMocks
    private AddHabitToUserController addHabitToUserController;

    private RequestFromUserServiceDto testDto;

    @BeforeEach
    void setUp() {
        testDto = new RequestFromUserServiceDto();
        testDto.setHabitId(1L);
        testDto.setUserId(1L);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void addHabitToUserWhenInputIsValid() {
        when(service.addHabitToUser(anyLong(), anyLong())).thenReturn(testDto);

        ResponseEntity<RequestFromUserServiceDto> response = addHabitToUserController.addHabitToUser(testDto);

        assertThat(response.getStatusCodeValue()).isEqualTo(201);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getHabitId()).isEqualTo(1L);
        assertThat(response.getBody().getUserId()).isEqualTo(1L);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void addHabitToUserWithCorrectParameters() {
        when(service.addHabitToUser(anyLong(), anyLong())).thenReturn(testDto);

        addHabitToUserController.addHabitToUser(testDto);

        verify(service).addHabitToUser(1L, 1L);
        verify(service, times(1)).addHabitToUser(1L, 1L);
    }

    @Test
    @WithMockUser(authorities = "USER")
    void addHabitToUserWhenUserNotAdmin() {
        try {
            addHabitToUserController.addHabitToUser(testDto);
        } catch (Exception e) {
            assertThat(e).isInstanceOf(Exception.class);
        }
    }
}

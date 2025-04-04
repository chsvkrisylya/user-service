package habittracker.userservice.unit.test.controller;

import habittracker.userservice.controller.SearchPeopleByHabitsController;
import habittracker.userservice.dto.habit.UsersByHabitsDto;
import habittracker.userservice.dto.habit.response.GetUsersByHabitsResponse;
import habittracker.userservice.dto.habit.response.HabitResponseStatus;
import habittracker.userservice.mapper.HabitsByUsersMapper;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.HabitIntegrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SearchPeopleByHabitsControllerTest {

    @Mock
    private HabitIntegrationService service;

    @Mock
    private HabitsByUsersMapper mapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SearchPeopleByHabitsController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void doSearchPeopleShouldReturnUsersWhenUsersExist() throws Exception {
        Long habitId = 1L;
        List<UsersByHabitsDto> usersByHabitsDtos = List.of(new UsersByHabitsDto(1L, "user1"));
        Map<Long, String> userMap = Map.of(1L, "user1");
        List<User> users = userMap.entrySet().stream()
                .map(entry -> {
                    User user = new User();
                    user.setId(entry.getKey());
                    user.setUsername(entry.getValue());
                    return user;
                })
                .collect(Collectors.toList());

        HabitResponseStatus status = new HabitResponseStatus(200, "Success");
        List<GetUsersByHabitsResponse> expectedResponse = List.of(new GetUsersByHabitsResponse(1L, "user1", status));

        when(service.getUsersByHabitId(habitId)).thenReturn(usersByHabitsDtos);
        when(userRepository.findAllById(anyList())).thenReturn(users);
        when(mapper.mapToGetUsersByHabitsList(usersByHabitsDtos)).thenReturn(expectedResponse);

        var result = mockMvc.perform(get("/search_people/{id}", habitId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertThat(content).contains("user1");
        assertThat(content).contains("Success");
    }

    @Test
    void doSearchPeopleShouldReturnNotFoundWhenNoUsersFound() throws Exception {
        Long habitId = 1L;
        when(service.getUsersByHabitId(habitId)).thenReturn(List.of());

        var result = mockMvc.perform(get("/search_people/{id}", habitId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(404);
    }
}
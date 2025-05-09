package habittracker.userservice.unit.test.mapper;

import habittracker.userservice.dto.habit.HabitCategoryDto;
import habittracker.userservice.dto.habit.HabitDto;
import habittracker.userservice.dto.habit.HabitEntityProjectionDto;
import habittracker.userservice.dto.habit.HabitStatusDto;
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

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat; // Используем статический импорт

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

class UserHabitMapperTest {
    private UserHabitMapper userHabitMapper;

    UserHabitMapperTest() {
    }

    @BeforeEach
    void setUp() {
        this.userHabitMapper = Mappers.getMapper(UserHabitMapper.class);
    }

    @Test
    @DisplayName("Должен корректно мапить HabitEntityProjectionDto в HabitDto")
    void shouldMapHabitEntityProjectionDtoToHabitDto() {
        // --- Given ---
        HabitEntityProjectionDto projectionDto = new HabitEntityProjectionDto();
        projectionDto.setId(1L);
        projectionDto.setName("Тестовая привычка");
        projectionDto.setDescription("Описание тестовой привычки");
        projectionDto.setStartDate(LocalDate.of(2024, 1, 1));
        projectionDto.setEndDate(LocalDate.of(2024, 12, 31));
        projectionDto.setStatus(HabitStatusDto.ACTIVE);
        projectionDto.setProgress(50.0);
        HabitCategoryDto categoryDto = new HabitCategoryDto();
        categoryDto.setId(10L);
        categoryDto.setName("Здоровье");
        projectionDto.setHabitCategory(categoryDto);

        // --- When ---
        HabitDto resultHabitDto = this.userHabitMapper.mapHabitDtoToProjectionDto(projectionDto);

        // --- Then ---
        assertThat(resultHabitDto).isNotNull()
                .satisfies(dto -> {
                    assertThat(dto.getId()).isEqualTo(projectionDto.getId());
                    assertThat(dto.getName()).isEqualTo(projectionDto.getName());
                    assertThat(dto.getDescription()).isEqualTo(projectionDto.getDescription());
                    assertThat(dto.getStartDate()).isEqualTo(projectionDto.getStartDate());
                    assertThat(dto.getEndDate()).isEqualTo(projectionDto.getEndDate());
                    assertThat(dto.getStatus()).isEqualTo(projectionDto.getStatus());
                    assertThat(dto.getProgress()).isEqualTo(projectionDto.getProgress());
                    assertThat(dto.getHabitCategory()).isNotNull()
                            .satisfies(cat -> {
                                assertThat(cat.getId()).isEqualTo(categoryDto.getId());
                                assertThat(cat.getName()).isEqualTo(categoryDto.getName());
                            });
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null HabitEntityProjectionDto")
    void shouldReturnNullWhenMappingNullProjectionDto() {
        // --- Given ---
        HabitEntityProjectionDto projectionDto = null;
        // --- When ---
        HabitDto resultHabitDto = this.userHabitMapper.mapHabitDtoToProjectionDto(projectionDto);
        // --- Then ---
        assertThat(resultHabitDto).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить HabitDto в CreationHabitResponse")
    void shouldMapHabitDtoToCreationHabitResponse() {
        // --- Given ---
        HabitDto habitDto = new HabitDto();
        habitDto.setId(2L);
        habitDto.setName("Утренняя зарядка");
        habitDto.setDescription("15 минут");
        habitDto.setStartDate(LocalDate.now());
        HabitResponseStatus expectedStatus = new HabitResponseStatus(201, "Привычка успешно создана");

        // --- When ---
        CreationHabitResponse resultResponse = this.userHabitMapper.mapToCreationHabitResponse(habitDto);

        // --- Then ---
        assertThat(resultResponse).isNotNull()
                .satisfies(response -> {
                    assertThat(response.getHabitName()).isEqualTo(habitDto.getName());
                    assertThat(response.getStatus()).isNotNull()
                            .satisfies(status -> {
                                assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                                assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                            });
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null HabitDto в CreationHabitResponse")
    void shouldReturnNullWhenMappingNullHabitDtoToCreationResponse() {
        // --- Given ---
        HabitDto habitDto = null;
        // --- When ---
        CreationHabitResponse resultResponse = this.userHabitMapper.mapToCreationHabitResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить Double прогресса в ProgressionHabitResponse")
    void shouldMapProgressToProgressionHabitResponse() {
        // --- Given ---
        Double habitProgress = 75.5;
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Прогресс привычки успешно получен");
        // --- When ---
        ProgressionHabitResponse resultResponse = this.userHabitMapper.mapToProgressionHabitResponse(habitProgress);
        // --- Then ---
        assertThat(resultResponse).isNotNull();
        assertThat(resultResponse.getProgress()).isEqualTo(habitProgress);
        assertThat(resultResponse.getStatus()).isNotNull()
                .satisfies(status -> {
                    assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                    assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null Double прогресса в ProgressionHabitResponse")
    void shouldReturnNullWhenMappingNullProgressToProgressionResponse() {
        // --- Given ---
        Double habitProgress = null;
        // --- When ---
        ProgressionHabitResponse resultResponse = this.userHabitMapper.mapToProgressionHabitResponse(habitProgress);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить HabitDto в UpdatedHabitResponse")
    void shouldMapHabitDtoToUpdatedHabitResponse() {
        // --- Given ---
        HabitDto habitDto = new HabitDto();
        habitDto.setId(3L);
        habitDto.setName("Читать книгу");
        habitDto.setProgress(25.0);
        habitDto.setDescription("30 минут в день");
        habitDto.setStartDate(LocalDate.now());
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Прогресс привычки успешно обновлён");
        // --- When ---
        UpdatedHabitResponse resultResponse = this.userHabitMapper.mapToUpdatedHabitResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNotNull();
        assertThat(resultResponse.getHabitName()).isEqualTo(habitDto.getName());
        assertThat(resultResponse.getProgress()).isEqualTo(habitDto.getProgress());
        assertThat(resultResponse.getStatus()).isNotNull()
                .satisfies(status -> {
                    assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                    assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null HabitDto в UpdatedHabitResponse")
    void shouldReturnNullWhenMappingNullHabitDtoToUpdatedResponse() {
        // --- Given ---
        HabitDto habitDto = null;
        // --- When ---
        UpdatedHabitResponse resultResponse = this.userHabitMapper.mapToUpdatedHabitResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить Boolean needsReminder в ReminderHabitResponse (true)")
    void shouldMapTrueToReminderHabitResponse() {
        // --- Given ---
        Boolean needsReminder = true;
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Статус напоминания успешно получен");
        // --- When ---
        ReminderHabitResponse resultResponse = this.userHabitMapper.mapToReminderHabitResponse(needsReminder);
        // --- Then ---
        assertThat(resultResponse).isNotNull();
        assertThat(resultResponse.getNeedsReminder()).isEqualTo(needsReminder);
        assertThat(resultResponse.getStatus()).isNotNull()
                .satisfies(status -> {
                    assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                    assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                });
    }

    @Test
    @DisplayName("Должен корректно мапить Boolean needsReminder в ReminderHabitResponse (false)")
    void shouldMapFalseToReminderHabitResponse() {
        // --- Given ---
        Boolean needsReminder = false;
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Статус напоминания успешно получен");
        // --- When ---
        ReminderHabitResponse resultResponse = this.userHabitMapper.mapToReminderHabitResponse(needsReminder);
        // --- Then ---
        assertThat(resultResponse).isNotNull();
        assertThat(resultResponse.getNeedsReminder()).isEqualTo(needsReminder);
        assertThat(resultResponse.getStatus()).isNotNull()
                .satisfies(status -> {
                    assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                    assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null Boolean в ReminderHabitResponse")
    void shouldReturnNullWhenMappingNullBooleanToReminderResponse() {
        // --- Given ---
        Boolean needsReminder = null;
        // --- When ---
        ReminderHabitResponse resultResponse = this.userHabitMapper.mapToReminderHabitResponse(needsReminder);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить HabitDto в GetByIdHabitResponse")
    void shouldMapHabitDtoToGetByIdHabitResponse() {
        // --- Given ---
        HabitDto habitDto = new HabitDto();
        habitDto.setId(4L);
        habitDto.setName("Прогулка");
        habitDto.setDescription("30 минут на свежем воздухе");
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Привычка по ID успешно получена");
        // --- When ---
        GetByIdHabitResponse resultResponse = this.userHabitMapper.mapToGetByIdHabitResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNotNull()
                .satisfies(response -> {
                    assertThat(response.getHabit()).isNotNull().isSameAs(habitDto)
                            .satisfies(h -> {
                                assertThat(h.getId()).isEqualTo(habitDto.getId());
                                assertThat(h.getName()).isEqualTo(habitDto.getName());
                            });
                    assertThat(response.getStatus()).isNotNull()
                            .satisfies(status -> {
                                assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                                assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                            });
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null HabitDto в GetByIdHabitResponse")
    void shouldReturnNullWhenMappingNullHabitDtoToGetByIdResponse() {
        // --- Given ---
        HabitDto habitDto = null;
        // --- When ---
        GetByIdHabitResponse resultResponse = this.userHabitMapper.mapToGetByIdHabitResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить HabitDto в GetAllHabitsResponse")
    void shouldMapHabitDtoToGetAllHabitsResponse() {
        // --- Given ---
        HabitDto habitDto = new HabitDto();
        habitDto.setId(5L);
        habitDto.setName("Медитация");
        habitDto.setDescription("10 минут тишины");
        habitDto.setProgress(100.0);
        habitDto.setStartDate(LocalDate.now());
        habitDto.setStatus(HabitStatusDto.COMPLETED);
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Все привычки успешно получены");
        // --- When ---
        GetAllHabitsResponse resultResponse = this.userHabitMapper.mapToGetAllHabitsResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNotNull()
                .satisfies(response -> {
                    assertThat(response.getId()).isEqualTo(habitDto.getId());
                    assertThat(response.getName()).isEqualTo(habitDto.getName());
                    assertThat(response.getDescription()).isEqualTo(habitDto.getDescription());
                    assertThat(response.getProgress()).isEqualTo(habitDto.getProgress());
                    assertThat(response.getStatus()).isNotNull()
                            .satisfies(status -> {
                                assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                                assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                            });
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null HabitDto в GetAllHabitsResponse")
    void shouldReturnNullWhenMappingNullHabitDtoToGetAllResponse() {
        // --- Given ---
        HabitDto habitDto = null;
        // --- When ---
        GetAllHabitsResponse resultResponse = this.userHabitMapper.mapToGetAllHabitsResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить список HabitDto в список GetAllHabitsResponse")
    void shouldMapHabitDtoListToGetAllHabitsResponseList() {
        // --- Given ---
        HabitDto habit1 = new HabitDto();
        habit1.setId(6L);
        habit1.setName("Планирование дня");
        habit1.setDescription("Вечером");
        habit1.setProgress(10.0);
        HabitDto habit2 = new HabitDto();
        habit2.setId(7L);
        habit2.setName("Запись в дневник");
        habit2.setDescription("Перед сном");
        habit2.setProgress(20.0);
        List<HabitDto> habitDtoList = List.of(habit1, habit2);
        // --- When ---
        List<GetAllHabitsResponse> resultList = this.userHabitMapper.mapToGetAllHabitsResponseList(habitDtoList);
        // --- Then ---
        assertThat(resultList).isNotNull().hasSize(2);

        // Проверяем первый элемент
        assertThat(resultList.get(0)).isNotNull()
                .satisfies(response -> {
                    assertThat(response.getId()).isEqualTo(habit1.getId());
                    assertThat(response.getName()).isEqualTo(habit1.getName());
                    assertThat(response.getDescription()).isEqualTo(habit1.getDescription());
                    assertThat(response.getProgress()).isEqualTo(habit1.getProgress());
                    assertThat(response.getStatus()).isNotNull()
                            .satisfies(status -> assertThat(status.getCode()).isEqualTo(200));
                });

        // Проверяем второй элемент
        assertThat(resultList.get(1)).isNotNull()
                .satisfies(response -> {
                    assertThat(response.getId()).isEqualTo(habit2.getId());
                    assertThat(response.getName()).isEqualTo(habit2.getName());
                    // --- ИСПРАВЛЕНА ДЛИНА СТРОКИ ---
                    assertThat(response.getDescription())
                            .isEqualTo(habit2.getDescription());
                    assertThat(response.getProgress()).isEqualTo(habit2.getProgress());
                    assertThat(response.getStatus()).isNotNull()
                            .satisfies(status -> assertThat(status.getCode()).isEqualTo(200));
                });
    }

    @Test
    @DisplayName("Должен возвращать пустой список при маппинге пустого списка HabitDto")
    void shouldReturnEmptyListWhenMappingEmptyHabitDtoList() {
        // --- Given ---
        List<HabitDto> habitDtoList = Collections.emptyList();
        // --- When ---
        List<GetAllHabitsResponse> resultList = this.userHabitMapper.mapToGetAllHabitsResponseList(habitDtoList);
        // --- Then ---
        assertThat(resultList).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null списка HabitDto")
    void shouldReturnNullWhenMappingNullHabitDtoList() {
        // --- Given ---
        List<HabitDto> habitDtoList = null;
        // --- When ---
        List<GetAllHabitsResponse> resultList = this.userHabitMapper.mapToGetAllHabitsResponseList(habitDtoList);
        // --- Then ---
        assertThat(resultList).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить HabitDto в UpdateFullHabitResponse")
    void shouldMapHabitDtoToUpdateFullHabitResponse() {
        // --- Given ---
        HabitDto habitDto = new HabitDto();
        habitDto.setId(8L);
        habitDto.setName("Изучение Java");
        habitDto.setDescription("1 час в день");
        habitDto.setProgress(60.0);
        habitDto.setStartDate(LocalDate.now());
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Привычка успешно обновлена полностью");
        // --- When ---
        UpdateFullHabitResponse resultResponse = this.userHabitMapper.mapToUpdateFullHabitResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNotNull()
                .satisfies(response -> {
                    assertThat(response.getHabitName()).isEqualTo(habitDto.getName());
                    assertThat(response.getDescription()).isEqualTo(habitDto.getDescription());
                    assertThat(response.getStatus()).isNotNull()
                            .satisfies(status -> {
                                assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                                assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                            });
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null HabitDto в UpdateFullHabitResponse")
    void shouldReturnNullWhenMappingNullHabitDtoToUpdateFullResponse() {
        // --- Given ---
        HabitDto habitDto = null;
        // --- When ---
        UpdateFullHabitResponse resultResponse = this.userHabitMapper.mapToUpdateFullHabitResponse(habitDto);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить Long ID в DeleteHabitResponse")
    void shouldMapHabitIdToDeleteHabitResponse() {
        // --- Given ---
        Long habitId = 99L;
        HabitResponseStatus expectedStatus = new HabitResponseStatus(204, "Привычка успешно удалена");
        // --- When ---
        DeleteHabitResponse resultResponse = this.userHabitMapper.mapToDeleteHabitResponse(habitId);
        // --- Then ---
        assertThat(resultResponse).isNotNull()
                .satisfies(response -> {
                    assertThat(response.getHabitId()).isEqualTo(habitId);
                    assertThat(response.getStatus()).isNotNull()
                            .satisfies(status -> {
                                assertThat(status.getCode()).isEqualTo(expectedStatus.getCode());
                                assertThat(status.getDescription()).isEqualTo(expectedStatus.getDescription());
                            });
                });
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null Long ID в DeleteHabitResponse")
    void shouldReturnNullWhenMappingNullHabitIdToDeleteResponse() {
        // --- Given ---
        Long habitId = null;
        // --- When ---
        DeleteHabitResponse resultResponse = this.userHabitMapper.mapToDeleteHabitResponse(habitId);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }

    @Test
    @DisplayName("Должен корректно мапить Page<HabitEntityProjectionDto> в FilterHabitsResponse")
    void shouldMapPageToFilterHabitsResponse() {
        // --- Given ---
        HabitEntityProjectionDto projection1 = new HabitEntityProjectionDto();
        projection1.setId(10L);
        projection1.setName("Фильтр 1");
        projection1.setDescription("Описание фильтра 1");
        projection1.setProgress(10.0);
        HabitEntityProjectionDto projection2 = new HabitEntityProjectionDto();
        projection2.setId(11L);
        projection2.setName("Фильтр 2");
        projection2.setDescription("Описание фильтра 2");
        projection2.setProgress(20.0);
        List<HabitEntityProjectionDto> projectionList = List.of(projection1, projection2);
        // --- ИСПРАВЛЕНА ДЛИНА СТРОКИ ---
        Page<HabitEntityProjectionDto> habitsPage = new PageImpl<>(
                projectionList, Pageable.unpaged(), projectionList.size()
        );
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Привычки успешно отфильтрованы");
        // --- When ---
        FilterHabitsResponse resultResponse = this.userHabitMapper.mapToFilterHabitsResponse(habitsPage);
        // --- Then ---
        assertThat(resultResponse).isNotNull();
        assertThat(resultResponse.getStatus()).isNotNull();
        assertThat(resultResponse.getStatus().getCode()).isEqualTo(expectedStatus.getCode());
        assertThat(resultResponse.getStatus().getDescription()).isEqualTo(expectedStatus.getDescription());
        assertThat(resultResponse.getHabits()).isNotNull().hasSize(2);

        // Проверяем первый элемент списка привычек
        assertThat(resultResponse.getHabits().get(0)).isNotNull()
                .satisfies(habit -> {
                    assertThat(habit.getId()).isEqualTo(projection1.getId());
                    assertThat(habit.getName()).isEqualTo(projection1.getName());
                    assertThat(habit.getDescription()) // Перенесено для возможного исправления, если нужно
                            .isEqualTo(projection1.getDescription());
                    assertThat(habit.getProgress()).isEqualTo(projection1.getProgress());
                });

        // Проверяем второй элемент списка привычек
        assertThat(resultResponse.getHabits().get(1)).isNotNull()
                .satisfies(habit -> {
                    assertThat(habit.getId()).isEqualTo(projection2.getId());
                    assertThat(habit.getName()).isEqualTo(projection2.getName());
                    assertThat(habit.getDescription()) // Перенесено для возможного исправления, если нужно
                            .isEqualTo(projection2.getDescription());
                    assertThat(habit.getProgress()).isEqualTo(projection2.getProgress());
                });
    }

    @Test
    @DisplayName("Должен корректно мапить пустую Page в FilterHabitsResponse")
    void shouldMapEmptyPageToFilterHabitsResponse() {
        // --- Given ---
        Page<HabitEntityProjectionDto> emptyPage = Page.empty();
        HabitResponseStatus expectedStatus = new HabitResponseStatus(200, "Привычки успешно отфильтрованы");
        // --- When ---
        FilterHabitsResponse resultResponse = this.userHabitMapper.mapToFilterHabitsResponse(emptyPage);
        // --- Then ---
        assertThat(resultResponse).isNotNull();
        assertThat(resultResponse.getStatus()).isNotNull();
        assertThat(resultResponse.getStatus().getCode()).isEqualTo(expectedStatus.getCode());
        assertThat(resultResponse.getStatus().getDescription()).isEqualTo(expectedStatus.getDescription());
        assertThat(resultResponse.getHabits()).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("Должен возвращать null при маппинге null Page в FilterHabitsResponse")
    void shouldReturnNullWhenMappingNullPageToFilterResponse() {
        // --- Given ---
        Page<HabitEntityProjectionDto> habitsPage = null;
        // --- When ---
        FilterHabitsResponse resultResponse = this.userHabitMapper.mapToFilterHabitsResponse(habitsPage);
        // --- Then ---
        assertThat(resultResponse).isNull();
    }
}
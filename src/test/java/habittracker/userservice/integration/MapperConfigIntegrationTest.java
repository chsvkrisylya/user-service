package habittracker.userservice.integration;

import habittracker.userservice.config.MapperConfig;
import habittracker.userservice.mapper.HabitsByUsersMapper;
import habittracker.userservice.mapper.UserHabitMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = MapperConfig.class)
public class MapperConfigIntegrationTest {
    // Внедрение бина UserHabitMapper
    @Autowired
    private UserHabitMapper userHabitMapper;

    // Внедрение бина HabitsByUsersMapper
    @Autowired
    private HabitsByUsersMapper habitsByUsersMapper;

    // Проверяем, что бин UserHabitMapper создан
    @Test
    @DisplayName("UserHabitMapper бин должен быть создан в контексте Spring")
    void userHabitMapperBeanShouldBeCreated() {
        assertThat(userHabitMapper).isNotNull();
    }

    // Проверяем, что бин HabitsByUsersMapper создан
    @Test
    @DisplayName("HabitsByUsersMapper бин должен быть создан в контексте Spring")
    void habitsByUsersMapperBeanShouldBeCreated() {
        assertThat(habitsByUsersMapper).isNotNull();
    }
}

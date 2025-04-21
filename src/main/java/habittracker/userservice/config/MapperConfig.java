package habittracker.userservice.config;

import habittracker.userservice.mapper.HabitsByUsersMapper;
import habittracker.userservice.mapper.UserHabitMapper;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapperConfig {
    @Bean
    public UserHabitMapper userHabitMapper() {
        return Mappers.getMapper(UserHabitMapper.class);
    }

    @Bean
    public HabitsByUsersMapper habitsByUsersMapper() {
        return Mappers.getMapper(HabitsByUsersMapper.class);
    }
}

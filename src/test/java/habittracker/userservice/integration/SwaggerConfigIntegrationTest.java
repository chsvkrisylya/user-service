package habittracker.userservice.integration;

import habittracker.userservice.config.SwaggerConfig;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = SwaggerConfig.class)
public class SwaggerConfigIntegrationTest {
    // Внедрение бина OpenAPI
    @Autowired
    private OpenAPI openAPI;

    // Проверяем, что бин OpenAPI создан и содержит ожидаемые значения
    @Test
    @DisplayName("OpenAPI бин должен быть создан и содержать ожидаемые значения")
    void openApiBeanShouldBeCreatedAndConfigured() {
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info).isNotNull();
        assertThat(info.getTitle()).isEqualTo("UserService API");
        assertThat(info.getDescription()).isEqualTo("API для операций с пользователями и их настройками");
        assertThat(info.getVersion()).isEqualTo("1.0.0");
    }
}

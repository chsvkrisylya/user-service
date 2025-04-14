package habittracker.userservice.integration;

import habittracker.userservice.UserServiceApplication;
import habittracker.userservice.model.UserAvatar;
import habittracker.userservice.repository.UserAvatarRepository;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = UserServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
public class UserAvatarRepositoryIntegrationTest {

    @Container
    public static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:4.4")
            .withExposedPorts(27017)
            .withStartupTimeout(Duration.ofSeconds(120));

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @DynamicPropertySource
    static void registerPgProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", () -> {
            Integer mongoPort = mongoDBContainer.getMappedPort(27017);
            return String.format("mongodb://localhost:%d/test", mongoPort);
        });
    }

    @Autowired
    private UserAvatarRepository userAvatarRepository;

    @BeforeEach
    void cleanBefore() {
        userAvatarRepository.deleteAll();
    }

    @Test
    void testFindByUserId() {
        UserAvatar avatar = new UserAvatar();
        avatar.setUserId(2L);
        avatar.setAvatarData(new byte[]{1, 2, 3});

        userAvatarRepository.save(avatar);

        UserAvatar found = userAvatarRepository.findByUserId(2L);

        assertThat(found).isNotNull();
        assertThat(found.getAvatarData()).isEqualTo(new byte[]{1, 2, 3});
    }

    @Test
    void testFindByUserIdNotFound() {
        UserAvatar found = userAvatarRepository.findByUserId(999L);
        assertThat(found).isNull();
    }
}
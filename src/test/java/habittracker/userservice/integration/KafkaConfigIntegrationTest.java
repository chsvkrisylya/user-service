package habittracker.userservice.integration;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.cdimascio.dotenv.Dotenv;

import java.io.File;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.DescribeTopicsResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.errors.TopicExistsException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.TestcontainersExtension;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@ExtendWith(TestcontainersExtension.class)
@SpringBootTest

public class KafkaConfigIntegrationTest {
    // тест-контейнер кафки
    @Container
    private static final KafkaContainer KAFKA_CONTAINER = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.3.0"));

    // загрузка переменных окружения из .env.local
    @BeforeAll
    static void loadEnv() {
        String dotenvPath =
                new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(
                entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers",
                KAFKA_CONTAINER::getBootstrapServers);
        registry.add("spring.datasource.url",
                ()
                        -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT="
                           + "FALSE");
        registry.add("USER_SERVICE_ACTUATOR_PORT",
                () -> "8085");
        registry.add("USER_SERVICE_SERVER_PORT",
                () -> "57870");
        registry.add("habit-service.ribbon.listOfServers",
                () -> "http://localhost:8080");
    }

    private AdminClient adminClient;

    @BeforeEach
    void setUp() throws ExecutionException, InterruptedException {
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                KAFKA_CONTAINER.getBootstrapServers());
        adminClient = AdminClient.create(props);

        createTopic(adminClient, "notificationTopic", 1, (short) 1);
    }

    @AfterEach
    void tearDown() {
        if (adminClient != null) {
            adminClient.close();
        }
    }

    @Test
    @DisplayName("Integration Kafka Test: testing topic creation")
    void testNotificationTopicCreation()
            throws ExecutionException, InterruptedException {
        // Получаем описание топика
        String topicName = "notificationTopic";
        DescribeTopicsResult describeTopicsResult =
                adminClient.describeTopics(Collections.singletonList(topicName));
        Map<String, TopicDescription> topicDescriptions =
                describeTopicsResult.all().get();

        // Проверяем, что топик существует
        assertThat(topicDescriptions).containsKey(topicName);

        // Получаем описание конкретного топика
        TopicDescription topicDescription = topicDescriptions.get(topicName);

        // Проверяем параметры топика
        assertThat(topicDescription.partitions()).hasSize(1);
        assertThat(topicDescription.partitions().get(0).replicas()).hasSize(1);
    }

    // Метод для создания топика
    private void createTopic(AdminClient adminClient, String topicName,
                             int numPartitions, short replicationFactor)
            throws ExecutionException, InterruptedException {
        NewTopic newTopic =
                new NewTopic(topicName, numPartitions, replicationFactor)
                        .configs(Collections.singletonMap("cleanup.policy", "delete"));

        CreateTopicsResult result =
                adminClient.createTopics(Collections.singletonList(newTopic));

        try {
            result.all()
                    .get(); // Блокируем до завершения операции создания топика
        } catch (ExecutionException e) {
            if (e.getCause() instanceof TopicExistsException) {
                // Топик уже существует, игнорируем ошибку
                System.out.println("Topic '" + topicName + "' already exists.");
            } else {
                throw e;
            }
        }
    }
}
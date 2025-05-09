package habittracker.userservice.unit.test.service;

import habittracker.userservice.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationServiceUnitTest {

    @Test
    void sendNotificationShouldSendMessageToKafka() {
        // Мокаем KafkaTemplate с обобщенными типами (String, String)
        KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);

        // Создаем экземпляр NotificationService с мокаем KafkaTemplate
        NotificationService notificationService = new NotificationService(kafkaTemplate);

        // Тестовое сообщение
        String testMessage = "Test Notification";

        // Вызываем метод sendNotification
        notificationService.sendNotification(testMessage);

        // Проверяем, что метод send был вызван с правильными аргументами
        verify(kafkaTemplate).send("notificationTopic", testMessage);

        // Проверка с использованием AssertJ
        assertThat(testMessage)
                .isNotNull() // Убедимся, что сообщение не null
                .isEqualTo("Test Notification"); // Проверим, что сообщение совпадает с ожидаемым значением
    }
}

package habittracker.userservice.unit.test.notification;

import habittracker.userservice.notification.NotificationMessage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationMessageTest {

    /**
     * Тест для проверки корректной установки и получения всех полей.
     * Проверяется, что email и сообщение корректно сохраняются и извлекаются.
     */
    @Test
    void shouldSetAndGetAllFields() {
        // Создаем объект NotificationMessage с тестовыми значениями
        NotificationMessage message = new NotificationMessage("test@email.com", "Test message");

        // Проверяем, что поля email и сообщение возвращаются правильно в одной цепочке
        assertThat(message)
                .extracting(NotificationMessage::getEmail, NotificationMessage::getMessage)
                .containsExactly("test@email.com", "Test message");
    }

    /**
     * Тест для проверки корректной работы методов equals и hashCode.
     * Проверяется, что два одинаковых объекта считаются равными.
     */
    @Test
    void shouldHandleEqualsAndHashCode() {
        // Создаем два одинаковых объекта NotificationMessage
        NotificationMessage message1 = new NotificationMessage("test@email.com", "Test message");
        NotificationMessage message2 = new NotificationMessage("test@email.com", "Test message");

        // Проверяем, что два объекта равны и имеют одинаковый hashCode в одной цепочке
        assertThat(message1)
                .isEqualTo(message2)
                .hasSameHashCodeAs(message2);

        // Меняем одно из полей в одном из объектов
        message2 = new NotificationMessage("other@email.com", "Test message");
        // Проверяем, что объекты теперь не равны
        assertThat(message1).isNotEqualTo(message2);
    }

    /**
     * Тест для проверки корректности работы метода toString.
     * Проверяется, что строковое представление объекта содержит email и сообщение.
     */
    @Test
    void shouldGenerateToString() {
        // Создаем объект NotificationMessage с тестовыми значениями
        NotificationMessage message = new NotificationMessage("test@email.com", "Test message");

        // Получаем строковое представление объекта
        String toString = message.toString();

        // Проверяем, что строка содержит email и сообщение в одной цепочке
        assertThat(toString)
                .contains("email=test@email.com")
                .contains("message=Test message");
    }
}

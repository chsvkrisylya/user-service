package habittracker.userservice.unit.test.notification;

import habittracker.userservice.notification.NotificationListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;

class NotificationListenerTest {

    private NotificationListener listener;

    @BeforeEach
    void setUp() {
        listener = new NotificationListener();
    }

    @Test
    void listenShouldProcessValidMessage() {
        String message = "Test message";
        NotificationListener spyListener = spy(listener);

        spyListener.listen(message);

        verify(spyListener).processMessage(message);  // Проверяем, что вызвался метод обработки
    }

    @Test
    void listenShouldSkipNullMessage() {
        NotificationListener spyListener = spy(listener);

        spyListener.listen(null);

        verify(spyListener, never()).processMessage(anyString());  // Метод не должен быть вызван
    }

    @Test
    void listenShouldCatchExceptionFromProcessing() {
        String message = "Oops";
        NotificationListener spyListener = spy(listener);

        doThrow(new RuntimeException("fail")).when(spyListener).processMessage(message);

        spyListener.listen(message);  // Не должен упасть с исключением

        verify(spyListener).processMessage(message);  // Метод вызван, но исключение поймано
    }

    @Test
    void processMessageShouldWorkNormally() {
        assertThatCode(() -> listener.processMessage("Some message"))
                .doesNotThrowAnyException();
    }

}

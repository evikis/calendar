package service;

import model.Event;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Сервис для уведомлений")
class NotificationServiceTest {

    @Test
    void testSendReminder() {
        NotificationService service = new NotificationService();
        Event event = new Event(1, 1, "Test Event",
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(2));

        assertDoesNotThrow(() -> service.sendReminder(event));
    }

    @Test
    void testSendReminderWithNull() {
        NotificationService service = new NotificationService();

        assertThrows(NullPointerException.class, () -> {
            service.sendReminder(null);
        });
    }
}
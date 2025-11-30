package controller;

import model.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repository.EventRepository;
import service.NotificationService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Сервис проверяющий панель событий")
class EventControllerTest {

    private EventController eventController;
    private EventRepository eventRepository;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        eventRepository = mock(EventRepository.class);
        notificationService = mock(NotificationService.class);
        eventController = new EventController();
    }

    @Test
    void testCreateEvent() {
        Event event = new Event(1, "Test Event", "Description",
                LocalDateTime.now(), LocalDateTime.now().plusHours(1));

        assertDoesNotThrow(() -> eventController.createEvent(event));
    }

    @Test
    void testGetEventsByUserId() {
        int userId = 1;
        List<Event> expectedEvents = Arrays.asList(
                new Event(1, userId, "Event 1", LocalDateTime.now(), LocalDateTime.now().plusHours(1)),
                new Event(2, userId, "Event 2", LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2))
        );

        List<Event> result = eventController.getEventsByUserId(userId);
        assertNotNull(result);
    }

    @Test
    void testGetEventsByMonth() {
        int userId = 1;
        int year = 2024;
        int month = 1;

        List<Event> result = eventController.getEventsByMonth(userId, year, month);

        assertNotNull(result);
    }

    @Test
    void testDeleteEvent() {
        int eventId = 1;

        assertDoesNotThrow(() -> eventController.deleteEvent(eventId));
    }

    @Test
    void testSaveEvent() {
        Event event = new Event(1, "Test Event", "Description",
                LocalDateTime.now(), LocalDateTime.now().plusHours(1));

        assertDoesNotThrow(() -> eventController.save(event));
    }
}
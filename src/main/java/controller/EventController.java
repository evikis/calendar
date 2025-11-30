package controller;

import model.Event;
import repository.EventRepository;
import service.NotificationService;

import java.util.List;

public class EventController {
    private final EventRepository eventRepository = new EventRepository();
    private final NotificationService notificationService = new NotificationService();

    public void createEvent(Event event) {
        eventRepository.save(event);
        scheduleReminder(event);
    }

    public void deleteEvent(int eventId) {
        eventRepository.delete(eventId);
    }

    public List<Event> getEventsByUserId(int userId) {
        return eventRepository.findByUserId(userId);
    }

    public void updateEvent(Event event) {
        eventRepository.update(event);
        scheduleReminder(event);
    }

    private void scheduleReminder(Event event) {
        notificationService.sendReminder(event);
    }

    public List<Event> getEventsByMonth(int userId, int year, int month) {
        return eventRepository.findByMonth(userId, year, month);
    }

    public void save(Event event) {
        createEvent(event);
    }
}
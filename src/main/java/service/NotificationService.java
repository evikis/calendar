package service;

import javafx.scene.control.Alert;
import model.Event;

public class NotificationService {
    public void sendReminder(Event event) {
        // В реальном приложении здесь была бы логика планирования уведомлений
        System.out.println("Напоминание: Событие '" + event.getTitle() + "' начнется в " + event.getStartTime());
    }

    public void showReminderAlert(Event event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Напоминание");
        alert.setHeaderText("Скоро начнется событие");
        alert.setContentText("Событие: '" + event.getTitle() + "'\nНачнется в: " + event.getStartTime().toLocalTime());
        alert.showAndWait();
    }
}
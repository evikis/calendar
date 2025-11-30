package view;

import controller.EventController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Event;
import model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class EventsView {

    private final User user;
    private final EventController eventController = new EventController();
    private ListView<Event> eventsList;

    public EventsView(User user) {
        this.user = user;
    }

    public Node getContent() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        Label title = new Label("События");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        eventsList = new ListView<>();
        eventsList.setCellFactory(param -> new ListCell<Event>() {
            @Override
            protected void updateItem(Event item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String startTime = item.getStartTime().toLocalTime().toString();
                    setText(String.format("%s (%s)", item.getTitle(), startTime));
                }
            }
        });

        Button addButton = new Button("Добавить событие");
        addButton.setOnAction(e -> showAddEventDialog());

        Button deleteButton = new Button("Удалить событие");
        deleteButton.setOnAction(e -> {
            Event selected = eventsList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                eventController.deleteEvent(selected.getId());
                refreshEvents();
            } else {
                showError("Выберите событие для удаления");
            }
        });

        HBox buttons = new HBox(10, addButton, deleteButton);
        buttons.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, eventsList, buttons);
        refreshEvents();
        return root;
    }

    private void refreshEvents() {
        List<Event> events = eventController.getEventsByUserId(user.getId());
        eventsList.getItems().setAll(events);
    }

    private void showAddEventDialog() {
        Dialog<Event> dialog = new Dialog<>();
        dialog.setTitle("Новое событие");

        TextField titleField = new TextField();
        titleField.setPromptText("Название события");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Описание события");
        descriptionArea.setPrefRowCount(3);

        DatePicker startDatePicker = new DatePicker(LocalDate.now());
        TextField startTimeField = new TextField("09:00");
        startTimeField.setPromptText("ЧЧ:ММ");

        DatePicker endDatePicker = new DatePicker(LocalDate.now());
        TextField endTimeField = new TextField("10:00");
        endTimeField.setPromptText("ЧЧ:ММ");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Название:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Описание:"), 0, 1);
        grid.add(descriptionArea, 1, 1);
        grid.add(new Label("Дата начала:"), 0, 2);
        grid.add(startDatePicker, 1, 2);
        grid.add(new Label("Время начала:"), 0, 3);
        grid.add(startTimeField, 1, 3);
        grid.add(new Label("Дата окончания:"), 0, 4);
        grid.add(endDatePicker, 1, 4);
        grid.add(new Label("Время окончания:"), 0, 5);
        grid.add(endTimeField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        // Добавляем кнопки
        ButtonType saveType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        // Обработка результата
        dialog.setResultConverter(buttonType -> {
            if (buttonType == saveType) {
                try {
                    // Парсим время
                    LocalTime startTime = LocalTime.parse(startTimeField.getText());
                    LocalTime endTime = LocalTime.parse(endTimeField.getText());

                    // Создаем LocalDateTime
                    LocalDateTime startDateTime = LocalDateTime.of(startDatePicker.getValue(), startTime);
                    LocalDateTime endDateTime = LocalDateTime.of(endDatePicker.getValue(), endTime);

                    // Создаем событие
                    return new Event(
                            user.getId(),
                            titleField.getText(),
                            descriptionArea.getText(),
                            startDateTime,
                            endDateTime
                    );
                } catch (Exception e) {
                    showError("Ошибка в формате времени. Используйте формат ЧЧ:ММ (например, 09:00)");
                    return null;
                }
            }
            return null;
        });

        Optional<Event> result = dialog.showAndWait();
        result.ifPresent(event -> {
            eventController.createEvent(event);
            refreshEvents();
        });
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
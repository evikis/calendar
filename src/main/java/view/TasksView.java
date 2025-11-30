package view;


import controller.TaskController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Task;
import model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TasksView {

    private final User user;
    private final TaskController taskController = new TaskController();
    private ListView<Task> tasksList;

    public TasksView(User user) {
        this.user = user;
    }

    public Node getContent() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        Label title = new Label("Задачи");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        tasksList = new ListView<>();
        tasksList.setCellFactory(param -> new ListCell<Task>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String deadline = item.getDeadline().toString();
                    String status = item.isCompleted() ? "✓" : "○";
                    setText(String.format("%s %s (%s) — %s",
                            status, item.getTitle(), item.getPriority(), deadline));
                }
            }
        });

        CheckBox showCompleted = new CheckBox("Показать выполненные");
        showCompleted.setOnAction(e -> refreshTasks(showCompleted.isSelected()));


        Button addButton = new Button("Добавить задачу");
        addButton.setOnAction(e -> showAddTaskDialog());

        Button completeButton = new Button("Отметить как выполненное");
        completeButton.setOnAction(e -> {
            Task selected = tasksList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selected.setCompleted(true);
                taskController.editTask(selected);
                refreshTasks(showCompleted.isSelected());
            } else {
                showError("Выберите задачу");
            }
        });

        HBox buttons = new HBox(10, addButton, completeButton);
        buttons.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                title,
                showCompleted,
                tasksList,
                buttons
        );

        refreshTasks(false); // По умолчанию — только невыполненные
        return root;
    }

    private void refreshTasks(boolean showCompleted) {
        try {
            List<Task> tasks;
            if (showCompleted) {
                tasks = taskController.getTasksByUserId(user.getId());
            } else {
                tasks = taskController.filterByStatus(user.getId(), false);
            }

            System.out.println("Загружены " + tasks.size() + " задачи для пользователя " + user.getId());
            tasksList.getItems().setAll(tasks);
        } catch (Exception e) {
            System.err.println("Задачи обновления ошибок: " + e.getMessage());
            e.printStackTrace();
            showError("Ошибка загрузки задач: " + e.getMessage());
        }
    }

    private void showAddTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Новая задача");

        TextField titleField = new TextField();
        titleField.setPromptText("Название задачи");

        DatePicker deadlinePicker = new DatePicker(LocalDate.now());
        deadlinePicker.setPromptText("Срок выполнения");

        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().setAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.MEDIUM);
        priorityCombo.setPromptText("Приоритет");

        VBox content = new VBox(10,
                new Label("Название:"), titleField,
                new Label("Срок:"), deadlinePicker,
                new Label("Приоритет:"), priorityCombo
        );
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);

        ButtonType saveType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveType) {
                if (titleField.getText().trim().isEmpty()) {
                    showError("Введите название задачи");
                    return null;
                }
                if (deadlinePicker.getValue() == null) {
                    showError("Выберите срок выполнения");
                    return null;
                }

                return new Task(
                        user.getId(),
                        titleField.getText().trim(),
                        "", // описание
                        priorityCombo.getValue(),
                        deadlinePicker.getValue()
                );
            }
            return null;
        });

        Optional<Task> result = dialog.showAndWait();
        result.ifPresent(task -> {
            try {
                taskController.addTask(task);
                // Обновляем список задач
                CheckBox showCompleted = (CheckBox) ((VBox) tasksList.getParent()).getChildren().get(1);
                refreshTasks(showCompleted.isSelected());
                System.out.println("Task added successfully: " + task.getTitle());
            } catch (Exception e) {
                System.err.println("Error adding task: " + e.getMessage());
                e.printStackTrace();
                showError("Ошибка при добавлении задачи: " + e.getMessage());
            }
        });
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.show();
    }
}


package controller;

import model.Task;
import repository.TaskRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class TaskController {
    private final TaskRepository taskRepository = new TaskRepository();

    public void addTask(Task task) {
        System.out.println("Добавить задачу: " + task.getTitle() + " для пользователя: " + task.getUserId());
        this.taskRepository.save(task);
        System.out.println("Задача успешно добавлена");
    }

    public void editTask(Task task) {
        taskRepository.update(task);
    }

    public void deleteTask(int taskId) {
        taskRepository.delete(taskId);
    }

    public List<Task> getTasksByUserId(int userId) {
        System.out.println("Загрузка задач для пользователя: " + userId);
        List<Task> tasks = this.taskRepository.findByUserId(userId);
        System.out.println("Загруженные " + tasks.size() + " задачи");
        return tasks;
    }

    public List<Task> getOverdueTasks(int userId) {
        List<Task> tasks = getTasksByUserId(userId);
        return tasks.stream()
                .filter(task -> !task.isCompleted() && task.getDeadline().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    public List<Task> filterByStatusAndPriority(int userId, boolean completed, Task.Priority priority) {
        List<Task> tasks = getTasksByUserId(userId);
        return tasks.stream()
                .filter(task -> task.isCompleted() == completed)
                .filter(task -> task.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Task> filterByPriority(int userId, Task.Priority priority) {
        List<Task> tasks = getTasksByUserId(userId);
        return tasks.stream()
                .filter(task -> task.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Task> filterByStatus(int userId, boolean completed) {
        List<Task> tasks = getTasksByUserId(userId);
        return tasks.stream()
                .filter(task -> task.isCompleted() == completed)
                .collect(Collectors.toList());
    }

    public List<Task> getTasksByDeadline(int userId, LocalDate deadline) {
        List<Task> tasks = getTasksByUserId(userId);
        return tasks.stream()
                .filter(task -> task.getDeadline().equals(deadline))
                .collect(Collectors.toList());
    }

    public List<Task> searchTasks(int userId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return taskRepository.findByUserId(userId);
        }

        String lowerKeyword = keyword.toLowerCase().trim();
        List<Task> tasks = getTasksByUserId(userId);

        return tasks.stream()
                .filter(task ->
                        task.getTitle().toLowerCase().contains(lowerKeyword) ||
                                (task.getDescription() != null &&
                                        task.getDescription().toLowerCase().contains(lowerKeyword))
                )
                .collect(Collectors.toList());
    }
}
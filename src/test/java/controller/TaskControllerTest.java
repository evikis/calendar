package controller;

import model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repository.TaskRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Сервис для задач")
class TaskControllerTest {

    private TaskController taskController;
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        taskController = new TaskController();
    }

    @Test
    void testAddTask() {
        Task task = new Task(1, "Test Task", "Description", Task.Priority.MEDIUM, LocalDate.now().plusDays(7));

        assertDoesNotThrow(() -> taskController.addTask(task));
    }

    @Test
    void testGetTasksByUserId() {
        int userId = 1;

        List<Task> result = taskController.getTasksByUserId(userId);
        assertNotNull(result);
    }

    @Test
    void testGetOverdueTasks() {
        int userId = 1;
        Task overdueTask = new Task(1, userId, "Overdue Task", "Description",
                Task.Priority.HIGH, LocalDate.now().minusDays(1), false);
        Task futureTask = new Task(2, userId, "Future Task", "Description",
                Task.Priority.MEDIUM, LocalDate.now().plusDays(1), false);

        List<Task> result = taskController.getOverdueTasks(userId);
        assertNotNull(result);
    }

    @Test
    void testFilterByStatus() {
        int userId = 1;
        boolean completed = false;

        List<Task> result = taskController.filterByStatus(userId, completed);
        assertNotNull(result);
    }

    @Test
    void testFilterByPriority() {
        int userId = 1;
        Task.Priority priority = Task.Priority.HIGH;

        List<Task> result = taskController.filterByPriority(userId, priority);
        assertNotNull(result);
    }

    @Test
    void testFilterByStatusAndPriority() {
        int userId = 1;
        boolean completed = false;
        Task.Priority priority = Task.Priority.MEDIUM;

        List<Task> result = taskController.filterByStatusAndPriority(userId, completed, priority);
        assertNotNull(result);
    }

    @Test
    void testGetTasksByDeadline() {
        int userId = 1;
        LocalDate deadline = LocalDate.now();

        List<Task> result = taskController.getTasksByDeadline(userId, deadline);
        assertNotNull(result);
    }

    @Test
    void testSearchTasks() {
        int userId = 1;
        String keyword = "meeting";

        List<Task> result = taskController.searchTasks(userId, keyword);
        assertNotNull(result);
    }

    @Test
    void testSearchTasksWithEmptyKeyword() {
        int userId = 1;
        String keyword = "";

        List<Task> result = taskController.searchTasks(userId, keyword);
        assertNotNull(result);
    }

    @Test
    void testSearchTasksWithNullKeyword() {
        int userId = 1;

        List<Task> result = taskController.searchTasks(userId, null);
        assertNotNull(result);
    }
}
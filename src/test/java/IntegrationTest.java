import controller.EventController;
import controller.TaskController;
import controller.UserController;
import model.Event;
import model.Task;
import model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Сервис для проверки взаимодействия компонентов")
class IntegrationTest {

    @Test
    void testUserRegistrationAndEventCreation() {
        UserController userController = new UserController();
        EventController eventController = new EventController();

        String username = "integration_user_" + System.currentTimeMillis();
        String email = "integration_" + System.currentTimeMillis() + "@test.com";
        String password = "integrationPass123";

        User registered = userController.register(username, password, email);
        assertNotNull(registered);

        User user = userController.login(username, password);
        assertNotNull(user);

        Event event = new Event(user.getId(), "Integration Test Event",
                "Test Description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2));

        assertDoesNotThrow(() -> eventController.createEvent(event));

        var events = eventController.getEventsByUserId(user.getId());
        assertNotNull(events);
    }

    @Test
    void testCompleteUserWorkflow() {
        UserController userController = new UserController();
        TaskController taskController = new TaskController();

        String username = "workflow_user_" + System.currentTimeMillis();
        String email = "workflow_" + System.currentTimeMillis() + "@test.com";
        String password = "workflowPass123";

        User registered = userController.register(username, password, email);
        assertNotNull(registered);

        User user = userController.login(username, password);
        assertNotNull(user);

        Task task = new Task(user.getId(), "Workflow Task", "Test task description",
                Task.Priority.HIGH, LocalDate.now().plusDays(5));

        taskController.addTask(task);

        var tasks = taskController.getTasksByUserId(user.getId());
        assertNotNull(tasks);

        var incompleteTasks = taskController.filterByStatus(user.getId(), false);
        assertNotNull(incompleteTasks);
    }
}
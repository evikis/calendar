package repository;

import model.Task;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    public void save(Task task) {
        String sql = "INSERT INTO tasks (user_id, title, description, priority, deadline, completed) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, task.getUserId());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getDescription());
            ps.setString(4, task.getPriority().name());
            ps.setString(5, task.getDeadline().toString());
            ps.setBoolean(6, task.isCompleted());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        task.setId(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при сохранении задачи: " + e.getMessage(), e);
        }
    }

    public List<Task> findByUserId(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY deadline";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setUserId(rs.getInt("user_id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setPriority(Task.Priority.fromString(rs.getString("priority")));
                task.setDeadline(LocalDate.parse(rs.getString("deadline")));
                task.setCompleted(rs.getBoolean("completed"));
                tasks.add(task);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске задач пользователя: " + e.getMessage(), e);
        }
        return tasks;
    }

    public void update(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, priority = ?, deadline = ?, completed = ? WHERE id = ? AND user_id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getPriority().name());
            ps.setString(4, task.getDeadline().toString());
            ps.setBoolean(5, task.isCompleted());
            ps.setInt(6, task.getId());
            ps.setInt(7, task.getUserId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при обновлении задачи: " + e.getMessage(), e);
        }
    }

    public void delete(int taskId) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, taskId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении задачи: " + e.getMessage(), e);
        }
    }
}
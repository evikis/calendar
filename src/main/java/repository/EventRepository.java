package repository;

import model.Event;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventRepository {

    public void save(Event event) {
        String sql = "INSERT INTO events (user_id, title, description, start_time, end_time) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, event.getUserId());
            ps.setString(2, event.getTitle());
            ps.setString(3, event.getDescription());
            ps.setString(4, event.getStartTime().toString());
            ps.setString(5, event.getEndTime().toString());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet resultSet = ps.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        event.setId(resultSet.getInt(1));
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при сохранении события: " + e.getMessage(), e);
        }
    }

    public void update(Event event) {
        String sql = "UPDATE events SET title = ?, description = ?, start_time = ?, end_time = ? WHERE id = ? AND user_id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, event.getTitle());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getStartTime().toString());
            ps.setString(4, event.getEndTime().toString());
            ps.setInt(5, event.getId());
            ps.setInt(6, event.getUserId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при обновлении события: " + e.getMessage(), e);
        }
    }

    public void delete(int eventId) {
        String sql = "DELETE FROM events WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, eventId);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                System.out.println("Событие с ID " + eventId + " не найдено");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении события: " + e.getMessage(), e);
        }
    }

    public Optional<Event> findById(int eventId) {
        String sql = "SELECT * FROM events WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, eventId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapEventFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске события: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Event> findByUserId(int userId) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE user_id = ? ORDER BY start_time";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapEventFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске событий пользователя: " + e.getMessage(), e);
        }
        return events;
    }

    public List<Event> findByDateRange(int userId, LocalDate startDate, LocalDate endDate) {
        List<Event> events = new ArrayList<>();
        String sql = """
                SELECT * FROM events
                WHERE user_id = ?
                    AND date(start_time) BETWEEN ? AND ?
                ORDER BY start_time
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, startDate.toString());
            ps.setString(3, endDate.toString());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapEventFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске событий по диапазону: " + e.getMessage(), e);
        }
        return events;
    }

    public List<Event> findByMonth(int userId, int year, int month) {
        List<Event> events = new ArrayList<>();
        String sql = """
            SELECT * FROM events 
            WHERE user_id = ?
              AND strftime('%Y', start_time) = ?
              AND strftime('%m', start_time) = ?
            ORDER BY start_time
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, String.format("%04d", year));
            ps.setString(3, String.format("%02d", month));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapEventFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске событий по месяцу: " + e.getMessage(), e);
        }
        return events;
    }

    private Event mapEventFromResultSet(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setId(rs.getInt("id"));
        event.setUserId(rs.getInt("user_id"));
        event.setTitle(rs.getString("title"));
        event.setDescription(rs.getString("description"));
        event.setStartTime(LocalDateTime.parse(rs.getString("start_time")));
        event.setEndTime(LocalDateTime.parse(rs.getString("end_time")));
        return event;
    }
}
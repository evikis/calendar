package repository;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Сервис для проверки бд")
class TestDatabaseManager {

    private static final String TEST_DB_URL = "jdbc:sqlite:test_calendar.db";

    @BeforeAll
    static void setup() {

    }

    @Test
    void testDatabaseConnection() {
        assertDoesNotThrow(() -> {
            try (Connection conn = DatabaseManager.getConnection()) {
                assertNotNull(conn);
                assertFalse(conn.isClosed());
            }
        });
    }

    @Test
    void testTablesExist() {
        assertDoesNotThrow(() -> {
            try (Connection conn = DatabaseManager.getConnection();
                 Statement stmt = conn.createStatement()) {

                ResultSet rs = stmt.executeQuery(
                        "SELECT name FROM sqlite_master WHERE type='table' AND name IN ('users', 'events', 'tasks')");

                int tableCount = 0;
                while (rs.next()) {
                    tableCount++;
                }

                assertEquals(3, tableCount, "Should have users, events, and tasks tables");
            }
        });
    }
}
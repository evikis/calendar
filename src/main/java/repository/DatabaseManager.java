package repository;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    public static final String DB_URL = "jdbc:sqlite:data/calendar.db";

    static {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                boolean created = dataDir.mkdirs();
                if (!created) {
                    throw new RuntimeException("Не удалось создать директорию data");
                }
            }
            initializeDatabase();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка инициализации базы данных", e);
        }
    }

    private static void initializeDatabase() {
        init();
    }

    public static void init() {
        try (Connection connection = DriverManager.getConnection(DB_URL)) {
            createUsersTable(connection);
            createEventsTable(connection);
            createTasksTable(connection);
            System.out.println("Database initialized successfully");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    private static void createUsersTable(Connection connection) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS users(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    passwordHash TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    createdAt TEXT DEFAULT CURRENT_TIMESTAMP
                )
                """;
        connection.createStatement().execute(sql);
    }

    private static void createEventsTable(Connection connection) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS events(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT,
                    start_time TEXT NOT NULL,
                    end_time TEXT NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
                """;
        connection.createStatement().execute(sql);
    }

    private static void createTasksTable(Connection connection) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS tasks(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT,
                    priority TEXT NOT NULL DEFAULT 'LOW',
                    deadline TEXT NOT NULL,
                    completed BOOLEAN NOT NULL DEFAULT FALSE,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
                """;
        connection.createStatement().execute(sql);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
}
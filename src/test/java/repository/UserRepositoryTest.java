package repository;

import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.sql.*;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Сервис для проверки бд")
class UserRepositoryTest {
    @InjectMocks
    private UserRepository userRepository;
    @Mock
    private Connection mockConnection;
    @Mock
    private PreparedStatement mockPreparedStatement;
    @Mock
    private ResultSet mockResultSet;

    @BeforeEach
    void cleanup() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM users");
        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        userRepository = new UserRepository();

        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
    }

    @Test
    void testSaveUser() throws SQLException {
        User user = new User();
        user.setUsername("testuser");
        user.setPasswordHash("hashedpassword");
        user.setEmail("test@email.com");

        when(mockConnection.prepareStatement(anyString(), anyInt())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);
        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        assertDoesNotThrow(() -> userRepository.save(user));
    }

    @Test
    void testFindByUsername() throws SQLException {
        User user = new User("testuser", "password", "test@email.com");
        assertDoesNotThrow(() -> userRepository.save(user));
        String username = "testuser";

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt("id")).thenReturn(1);
        when(mockResultSet.getString("username")).thenReturn(username);
        when(mockResultSet.getString("passwordHash")).thenReturn("hash");
        when(mockResultSet.getString("email")).thenReturn("test@email.com");
        when(mockResultSet.getString("createdAt")).thenReturn("2024-01-01T12:00:00");

        assertDoesNotThrow(() -> {
            User result = userRepository.findByUsername(username);
            assertNotNull(result);
        });
    }

    @Test
    void testFindByUsernameNotFound() throws SQLException {
        String username = "nonexistent";

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        User result = userRepository.findByUsername(username);
        assertNull(result);
    }

    @Test
    void testUpdateUser() throws SQLException {
        User user = new User();
        user.setId(1);
        user.setUsername("updateduser");
        user.setPasswordHash("newhash");
        user.setEmail("updated@email.com");

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        assertDoesNotThrow(() -> userRepository.update(user));
    }
}
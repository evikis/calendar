package controller;

import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import repository.UserRepository;
import service.EncryptionService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserController userController;

    private User testUser;

    @BeforeEach
    void setUp() {
        userController = new UserController(userRepository);
        testUser = new User("testuser", EncryptionService.hashPassword("password"), "test@email.com");
        testUser.setId(1);
    }

    @Test
    void testRegisterSuccess() {
        when(userRepository.findByUsername("newuser")).thenReturn(null);
        doNothing().when(userRepository).save(any(User.class));

        User result = userController.register("newuser", "password", "new@email.com");

        assertNotNull(result);
        assertEquals("newuser", result.getUsername());

        verify(userRepository).findByUsername("newuser");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterWithExistingUsername() {
        when(userRepository.findByUsername("testuser")).thenReturn(testUser);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                userController.register("testuser", "password", "test@email.com")
        );

        assertTrue(exception.getMessage().contains("уже существует"));
        verify(userRepository, never()).save(any(User.class));
    }
}
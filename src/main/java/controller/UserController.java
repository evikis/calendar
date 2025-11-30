package controller;

import model.User;
import repository.UserRepository;
import service.EncryptionService;

public class UserController {
    private final UserRepository userRepository;

    public UserController() {
        this.userRepository = new UserRepository();
    }

    // Конструктор для тестов
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String password, String email) {
        User existingUser = userRepository.findByUsername(username);
        if (existingUser != null) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }

        String hashedPassword = EncryptionService.hashPassword(password);
        User newUser = new User(username, hashedPassword, email);
        userRepository.save(newUser);

        return newUser;
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Имя пользователя и пароль обязательны");
        }

        User user = userRepository.findByUsername(username.trim());
        if (user == null) {
            throw new IllegalArgumentException("Пользователь не найден");
        }

        if (!EncryptionService.checkPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        return user;
    }

    public void updateProfile(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is null");
        }
        userRepository.update(user);
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId);
        if (user == null) {
            return false;
        }

        if (!EncryptionService.checkPassword(oldPassword, user.getPasswordHash())) {
            return false;
        }

        String newHash = EncryptionService.hashPassword(newPassword);
        user.setPasswordHash(newHash);
        userRepository.update(user);
        return true;
    }

    public boolean exists(String username) {
        return userRepository.findByUsername(username) != null;
    }
}
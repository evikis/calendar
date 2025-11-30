package view;


import controller.UserController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.User;

public class ProfileView {

    private final User user;
    private final UserController userController = new UserController();
    private final Stage stage;


    public ProfileView(User user, Stage stage) {
        this.user = user;
        this.stage = stage;

    }

    public Node getContent() {
        GridPane root = new GridPane();
        root.setAlignment(Pos.CENTER);
        root.setHgap(10);
        root.setVgap(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f9f9f9;");

        Label title = new Label("Профиль пользователя");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        GridPane.setConstraints(title, 0, 0, 2, 1);

        Label usernameLabel = new Label("Имя пользователя:");
        usernameLabel.setStyle("-fx-font-weight: bold;");
        TextField usernameField = new TextField(user.getUsername());
        usernameField.setEditable(false);
        GridPane.setConstraints(usernameLabel, 0, 1);
        GridPane.setConstraints(usernameField, 1, 1);

        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-weight: bold;");
        TextField emailField = new TextField(user.getEmail());
        emailField.setEditable(false);
        GridPane.setConstraints(emailLabel, 0, 2);
        GridPane.setConstraints(emailField, 1, 2);

        Label createdLabel = new Label("Дата регистрации:");
        createdLabel.setStyle("-fx-font-weight: bold;");
        Label createdValue = new Label(user.getCreatedAt() != null ?
                user.getCreatedAt().toString() : "Не указана");
        GridPane.setConstraints(createdLabel, 0, 3);
        GridPane.setConstraints(createdValue, 1, 3);

        Button changePasswordButton = new Button("Сменить пароль");
        changePasswordButton.setOnAction(e -> showChangePasswordDialog());
        GridPane.setConstraints(changePasswordButton, 0, 4, 2, 1);

        Button logoutButton = new Button("Выйти из аккаунта");
        logoutButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutButton.setOnAction(e -> logout());
        GridPane.setConstraints(logoutButton, 0, 5, 2, 1);

        root.getChildren().addAll(title, usernameLabel, usernameField, emailLabel,
                emailField, createdLabel, createdValue,
                changePasswordButton, logoutButton);

        return root;
    }

    private void logout() {
        // Подтверждение выхода
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Подтверждение выхода");
        confirmAlert.setHeaderText("Вы уверены, что хотите выйти?");
        confirmAlert.setContentText("Для повторного входа потребуется ввести логин и пароль.");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Создаем новый экран логина
                    LoginView loginView = new LoginView(stage);
                    stage.setScene(loginView.getScene());
                    stage.setTitle("Calendar App - Login");

                    // Показываем сообщение об успешном выходе
                    Alert infoAlert = new Alert(Alert.AlertType.INFORMATION);
                    infoAlert.setTitle("Выход выполнен");
                    infoAlert.setHeaderText(null);
                    infoAlert.setContentText("Вы успешно вышли из системы.");
                    infoAlert.showAndWait();

                } catch (Exception e) {
                    showError("Ошибка при выходе: " + e.getMessage());
                }
            }
        });
    }

    private void showChangePasswordDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Смена пароля");

        PasswordField oldPassword = new PasswordField();
        oldPassword.setPromptText("Старый пароль");

        PasswordField newPassword = new PasswordField();
        newPassword.setPromptText("Новый пароль");

        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Подтвердите новый пароль");

        VBox content = new VBox(10,
                new Label("Старый пароль:"), oldPassword,
                new Label("Новый пароль:"), newPassword,
                new Label("Новый пароль:"), confirmPassword
        );
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);

        dialog.getDialogPane().setContent(content);

        ButtonType changeType = new ButtonType("Сменить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(changeType, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == changeType) {
                if (oldPassword.getText().isEmpty() || newPassword.getText().isEmpty() ||
                        confirmPassword.getText().isEmpty()) {
                    showError("Заполните все поля");
                    return null;
                }

                // Проверяем совпадение новых паролей
                if (!newPassword.getText().equals(confirmPassword.getText())) {
                    showError("Новые пароли не совпадают");
                    return null;
                }

                // Проверяем длину пароля
                if (newPassword.getText().length() < 4) {
                    showError("Пароль должен содержать минимум 4 символа");
                    return null;
                }

                // Меняем пароль
                boolean success = userController.changePassword(
                        user.getId(),
                        oldPassword.getText(),
                        newPassword.getText()
                );

                if (success) {
                    showInfo("Пароль успешно изменён");
                } else {
                    showError("Неверный старый пароль");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Успешно");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

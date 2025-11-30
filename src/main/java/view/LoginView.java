package view;

import controller.UserController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.User;

import java.net.URL;

public class LoginView {
    private final UserController userController = new UserController();
    private Stage stage;

    public LoginView(Stage stage) {
        this.stage = stage;
    }


    public Scene getScene() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");

        Label title = new Label("Календарь");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Управляйте своими событиями и задачами");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #e0e0e0;");

        VBox loginBox = new VBox(15);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(30));
        loginBox.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        loginBox.setMaxWidth(350);

        Label loginTitle = new Label("Вход в систему");
        loginTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Имя пользователя");
        usernameField.setPrefWidth(250);
        usernameField.setStyle("-fx-padding: 10px;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");
        passwordField.setPrefWidth(250);
        passwordField.setStyle("-fx-padding: 10px;");

        Button loginButton = new Button("Войти");
        loginButton.setPrefWidth(250);
        loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px;");
        loginButton.setOnAction(event -> handleLogin(usernameField.getText(), passwordField.getText()));

        Button registerButton = new Button("Создать аккаунт");
        registerButton.setPrefWidth(250);
        registerButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-padding: 10px;");
        registerButton.setOnAction(event -> showRegisterDialog());

        loginBox.getChildren().addAll(loginTitle, usernameField, passwordField, loginButton, registerButton);

        root.getChildren().addAll(title, subtitle, loginBox);

        Scene scene = new Scene(root, 500, 600);
        //scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        try {
            URL cssUrl = getClass().getResource("/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            } else {
                System.out.println("CSS файл не найден");
            }
        } catch (Exception e) {
            System.out.println("Ошибка загрузки CSS: " + e.getMessage());
        }

        return scene;
    }

    private void handleLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            showError("Заполните все поля");
            return;
        }

        try {
            User user = userController.login(username, password);
            DashboardView dashboard = new DashboardView(stage, user);
            stage.setScene(dashboard.getScene());
            stage.setTitle("Календарь - " + user.getUsername());
            stage.centerOnScreen();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showRegisterDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Создание аккаунта");
        dialog.setHeaderText("Заполните данные для регистрации");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Имя пользователя");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Подтвердите пароль");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Имя пользователя:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Пароль:"), 0, 2);
        grid.add(passwordField, 1, 2);
        grid.add(new Label("Подтверждение:"), 0, 3);
        grid.add(confirmPasswordField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        ButtonType registerType = new ButtonType("Создать аккаунт", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerType, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == registerType) {
                try {
                    if (!passwordField.getText().equals(confirmPasswordField.getText())) {
                        showError("Пароли не совпадают");
                        return null;
                    }
                    return userController.register(
                            usernameField.getText(),
                            passwordField.getText(),
                            emailField.getText()
                    );
                } catch (Exception e) {
                    showError(e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(user -> {
            showInfo("Аккаунт " + user.getUsername() + " успешно создан!");
            handleLogin(user.getUsername(), passwordField.getText());
        });
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Успешно");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
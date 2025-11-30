package view;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import model.User;

import java.net.URL;

public class DashboardView {
    private final Stage stage;
    private final User user;

    public DashboardView(Stage stage, User user) {
        this.stage = stage;
        this.user = user;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();

        //меню
        MenuBar menuBar = createMenuBar();
        root.setTop(menuBar);

        TabPane tabPane = new TabPane();

        //вкладки
        Tab calendarTab = new Tab("Календарь", new CalendarView(user).getContent());
        Tab eventsTab = new Tab("События", new EventsView(user).getContent());
        Tab tasksTab = new Tab("Задачи", new TasksView(user).getContent());
        Tab profileTab = new Tab("Профиль", new ProfileView(user, stage).getContent());

        tabPane.getTabs().addAll(calendarTab, eventsTab, tasksTab, profileTab);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        root.setCenter(tabPane);

//        StatusBar statusBar = new StatusBar();
//        statusBar.setText("Добро пожаловать, " + user.getUsername() + "! | " + java.time.LocalDate.now());
//        root.setBottom(statusBar);

        Scene scene = new Scene(root, 1200, 800);
        //scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        try {
            URL cssUrl = getClass().getResource("/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            } else {
                System.out.println("CSS файл не найден в DashboardView");
            }
        } catch (Exception e) {
            System.out.println("ошибка загрузки CSS в DashboardView: " + e.getMessage());
        }

        return scene;
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // Меню Файл
        Menu fileMenu = new Menu("Файл");
        MenuItem exitItem = new MenuItem("Выход");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().addAll(exitItem);

        // Меню Вид
        Menu viewMenu = new Menu("Вид");
        CheckMenuItem darkModeItem = new CheckMenuItem("Темная тема");
        viewMenu.getItems().addAll(darkModeItem);

        // Меню Справка
        Menu helpMenu = new Menu("Справка");
        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(e -> showAboutDialog());
        helpMenu.getItems().addAll(aboutItem);

        menuBar.getMenus().addAll(fileMenu, viewMenu, helpMenu);
        return menuBar;
    }

    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("Календарь Desktop");
        alert.setContentText("Версия 1.0\n\nДесктоп приложение для управления\nсобытиями и задачами");
        alert.showAndWait();
    }

    //класс статус бара
    private static class StatusBar extends Label {
        public StatusBar() {
            setStyle("-fx-background-color: #e0e0e0; -fx-padding: 5px; -fx-border-color: #c0c0c0; -fx-border-width: 1px 0 0 0;");
        }
    }
}
package view;

import javafx.application.Application;
import javafx.stage.Stage;

public class CalendarDesktopApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("Starting application...");
            LoginView loginView = new LoginView(primaryStage);
            primaryStage.setScene(loginView.getScene());
            primaryStage.setTitle("Calendar App");
            primaryStage.show();
            System.out.println("Application started successfully");
        } catch (Exception e) {
            System.err.println("Failed to start application: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        System.out.println("Launching JavaFX application...");
        launch(args);
    }
}
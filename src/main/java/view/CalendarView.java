package view;

import controller.EventController;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Event;
import model.User;

public class CalendarView {
    private final User user;
    private final EventController eventController = new EventController();
    private LocalDate currentDate;
    private VBox root;
    private Label monthLabel;

    public CalendarView(User user) {
        this.user = user;
        this.currentDate = LocalDate.now();
    }

    public Node getContent() {
        root = new VBox(15);
        root.setPadding(new Insets(20));

        HBox header = createHeader();
        GridPane calendarGrid = createCalendarGrid();
        root.getChildren().addAll(header, calendarGrid);
        return root;
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER);

        Button prevButton = new Button("←");
        prevButton.setOnAction(e -> {
            currentDate = currentDate.minusMonths(1);
            refreshCalendar();
        });

        Button nextButton = new Button("→");
        nextButton.setOnAction(e -> {
            currentDate = currentDate.plusMonths(1);
            refreshCalendar();
        });

        Button todayButton = new Button("Сегодня");
        todayButton.setOnAction(e -> {
            currentDate = LocalDate.now();
            refreshCalendar();
        });

        monthLabel = new Label();
        monthLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        updateMonthLabel();

        header.getChildren().addAll(prevButton, monthLabel, nextButton, todayButton);
        return header;
    }

    private void updateMonthLabel() {
        String monthName = currentDate.getMonth().toString();
        monthLabel.setText(monthName + " " + currentDate.getYear());
    }

    private GridPane createCalendarGrid() {
        GridPane calendarGrid = new GridPane();
        calendarGrid.setHgap(2);
        calendarGrid.setVgap(2);
        calendarGrid.setPadding(new Insets(10));
        calendarGrid.setStyle("-fx-background-color: #f8f9fa;");

        // Заголовки дней недели
        String[] days = {"ВС", "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ"};
        for (int i = 0; i < 7; i++) {
            Label dayLabel = new Label(days[i]);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-alignment: center; -fx-padding: 10px;");
            dayLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            GridPane.setHgrow(dayLabel, Priority.ALWAYS);
            calendarGrid.add(dayLabel, i, 0);
        }

        fillCalendarGrid(calendarGrid);
        return calendarGrid;
    }

    private void fillCalendarGrid(GridPane calendarGrid) {
        YearMonth yearMonth = YearMonth.from(currentDate);
        LocalDate firstDayOfMonth = yearMonth.atDay(1);
        int daysInMonth = yearMonth.lengthOfMonth();
        int offset = firstDayOfMonth.getDayOfWeek().getValue() % 7;

        List<Event> events = eventController.getEventsByMonth(user.getId(),
                currentDate.getYear(), currentDate.getMonthValue());

        int row = 1;
        int col = offset;

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = yearMonth.atDay(day);
            VBox dayCell = createDayCell(date, events);
            calendarGrid.add(dayCell, col, row);

            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createDayCell(LocalDate date, List<Event> events) {
        VBox dayCell = new VBox(2);
        dayCell.setPadding(new Insets(5));
        dayCell.setStyle("-fx-border-color: #dee2e6; -fx-border-width: 1px;");
        dayCell.setPrefSize(100, 80);

        Label dayLabel = new Label(String.valueOf(date.getDayOfMonth()));
        dayLabel.setStyle("-fx-font-weight: bold;");

        if (date.equals(LocalDate.now())) {
            dayCell.setStyle("-fx-border-color: #dee2e6; -fx-border-width: 1px; -fx-background-color: #e3f2fd;");
            dayLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1976d2;");
        }

        dayCell.getChildren().add(dayLabel);

        // Показываем события для этого дня
        List<Event> dayEvents = events.stream()
                .filter(e -> e.getStartTime().toLocalDate().equals(date))
                .limit(3)
                .toList();

        for (Event event : dayEvents) {
            Label eventLabel = new Label("• " + event.getTitle());
            eventLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
            eventLabel.setWrapText(true);
            dayCell.getChildren().add(eventLabel);
        }

        if (dayEvents.size() > 3) {
            Label moreLabel = new Label("... ещё " + (dayEvents.size() - 3));
            moreLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #999;");
            dayCell.getChildren().add(moreLabel);
        }

        return dayCell;
    }

    private void refreshCalendar() {
        updateMonthLabel();

        // Обновляем календарь в root
        if (root != null && root.getChildren().size() > 1) {
            root.getChildren().remove(1);
            root.getChildren().add(createCalendarGrid());
        }
    }
}
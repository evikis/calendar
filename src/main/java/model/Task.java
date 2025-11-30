package model;

import java.time.LocalDate;

public class Task {
    private int id;
    private int userId;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate deadline;
    private boolean completed;

    public Task() {
    }

    public Task(int id, int userId, String title, String description, Priority priority, LocalDate deadline, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.deadline = deadline;
        this.completed = completed;
    }

    //Конструктор для новой задачи
    public Task(int userId, String title, String description, Priority priority, LocalDate deadline) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.deadline = deadline;
        this.completed = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public enum Priority {
        LOW, MEDIUM, HIGH;

        public static Priority fromString(String value) {
            if (value == null) {
                return LOW;
            }
            try {
                return valueOf(value.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.err.println("Некорректное значение приоритета: " + value + ". Используется LOW.");
                return LOW;
            }
        }
    }

    @Override
    public String toString() {
        String status = completed ? "✓" : "○";
        return String.format("%s %s (%s) — %s", status, title, priority, deadline);
    }
}
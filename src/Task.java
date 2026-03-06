package newproject.src;

import java.time.LocalDateTime;

public class Task {

    private String title;
    private String description;
    private LocalDateTime dueDateTime;
    private String priority;
    private String status;

    public Task(String title, String description,
                LocalDateTime dueDateTime,
                String priority, String status) {

        this.title = title;
        this.description = description;
        this.dueDateTime = dueDateTime;
        this.priority = priority;
        this.status = status;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDueDateTime() { return dueDateTime; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDueDateTime(LocalDateTime dueDateTime) { this.dueDateTime = dueDateTime; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setStatus(String status) { this.status = status; }
}
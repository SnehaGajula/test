package com.taskmanagement.dto;

import com.taskmanagement.model.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class CreateTaskRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Scheduled date/time is required")
    private LocalDateTime scheduledDateTime;

    @NotNull(message = "Priority is required")
    private Priority priority;

    @NotNull(message = "Assigned user ID is required")
    private Long assignedUserId;

    public CreateTaskRequest() {}

    public CreateTaskRequest(String title, String description, LocalDateTime scheduledDateTime,
                           Priority priority, Long assignedUserId) {
        this.title = title;
        this.description = description;
        this.scheduledDateTime = scheduledDateTime;
        this.priority = priority;
        this.assignedUserId = assignedUserId;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getScheduledDateTime() { return scheduledDateTime; }
    public void setScheduledDateTime(LocalDateTime scheduledDateTime) { this.scheduledDateTime = scheduledDateTime; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Long getAssignedUserId() { return assignedUserId; }
    public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }
}

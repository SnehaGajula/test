package com.taskmanagement.dto;

import com.taskmanagement.model.enums.Priority;
import com.taskmanagement.model.enums.TaskStatus;

import java.time.LocalDateTime;

public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private UserResponse assignedUser;
    private LocalDateTime scheduledDateTime;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private String approvalComment;
    private UserResponse approvedBy;

    public TaskResponse() {}

    public TaskResponse(Long id, String title, String description, TaskStatus status, Priority priority,
                       UserResponse assignedUser, LocalDateTime scheduledDateTime, LocalDateTime createdDate,
                       LocalDateTime updatedDate, String approvalComment, UserResponse approvedBy) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.assignedUser = assignedUser;
        this.scheduledDateTime = scheduledDateTime;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
        this.approvalComment = approvalComment;
        this.approvedBy = approvedBy;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public UserResponse getAssignedUser() { return assignedUser; }
    public void setAssignedUser(UserResponse assignedUser) { this.assignedUser = assignedUser; }

    public LocalDateTime getScheduledDateTime() { return scheduledDateTime; }
    public void setScheduledDateTime(LocalDateTime scheduledDateTime) { this.scheduledDateTime = scheduledDateTime; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(LocalDateTime updatedDate) { this.updatedDate = updatedDate; }

    public String getApprovalComment() { return approvalComment; }
    public void setApprovalComment(String approvalComment) { this.approvalComment = approvalComment; }

    public UserResponse getApprovedBy() { return approvedBy; }
    public void setApprovedBy(UserResponse approvedBy) { this.approvedBy = approvedBy; }
}

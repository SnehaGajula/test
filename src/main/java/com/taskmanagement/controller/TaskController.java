package com.taskmanagement.controller;

import com.taskmanagement.dto.ApprovalRequest;
import com.taskmanagement.dto.CreateTaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.model.enums.TaskStatus;
import com.taskmanagement.service.TaskService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        TaskResponse response = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long assignedUserId) {
        List<TaskResponse> tasks = taskService.getTasks(status, sortBy, sortDir, assignedUserId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id) {
        TaskResponse task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<TaskResponse> approveOrRejectTask(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request) {
        TaskResponse response = taskService.approveOrRejectTask(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export.csv")
    public void exportTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long assignedUserId,
            HttpServletResponse response) throws IOException {

        List<TaskResponse> tasks = taskService.getTasks(status, sortBy, sortDir, assignedUserId);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"tasks.csv\"");

        PrintWriter writer = response.getWriter();
        
        // CSV Header
        writer.println("ID,Title,Description,Status,Priority,Assigned User,Scheduled Date/Time,Created Date,Approval Comment,Approved By");

        // CSV Data
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (TaskResponse task : tasks) {
            writer.printf("%d,\"%s\",\"%s\",%s,%s,%s,%s,%s,\"%s\",%s%n",
                    task.getId(),
                    escapeCSV(task.getTitle()),
                    escapeCSV(task.getDescription()),
                    task.getStatus(),
                    task.getPriority(),
                    task.getAssignedUser() != null ? task.getAssignedUser().getUsername() : "",
                    task.getScheduledDateTime() != null ? task.getScheduledDateTime().format(formatter) : "",
                    task.getCreatedDate() != null ? task.getCreatedDate().format(formatter) : "",
                    escapeCSV(task.getApprovalComment()),
                    task.getApprovedBy() != null ? task.getApprovedBy().getUsername() : ""
            );
        }

        writer.flush();
    }

    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\"", "\"\"");
    }
}

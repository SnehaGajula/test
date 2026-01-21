package com.taskmanagement.controller;

import com.taskmanagement.model.entity.User;
import com.taskmanagement.service.TaskService;
import com.taskmanagement.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final TaskService taskService;
    private final UserService userService;

    public DashboardController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        User currentUser = userService.getCurrentUser();
        
        Map<String, Object> stats = new HashMap<>();
        
        // Stats for current user
        stats.put("myPendingCount", taskService.countPendingTasksForUser(currentUser));
        stats.put("myApprovedCount", taskService.countApprovedTasksForUser(currentUser));
        stats.put("myRejectedCount", taskService.countRejectedTasksForUser(currentUser));
        
        // Stats for all users (visible to MANAGER/ADMIN)
        switch (currentUser.getRole()) {
            case MANAGER, ADMIN -> stats.put("allPendingCount", taskService.countPendingTasksForAll());
            default -> stats.put("allPendingCount", 0L);
        }
        
        return ResponseEntity.ok(stats);
    }
}

package com.taskmanagement.controller;

import com.taskmanagement.dto.UserResponse;
import com.taskmanagement.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/current")
    public ResponseEntity<UserResponse> getCurrentUser() {
        UserResponse user = userService.mapToUserResponse(userService.getCurrentUser());
        return ResponseEntity.ok(user);
    }
}

package com.taskmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/")
    public String redirectToRoot() {
        return "redirect:/ui/dashboard";
    }

    @GetMapping("/ui/dashboard")
    public String dashboard() {
        return "forward:/dashboard.html";
    }

    @GetMapping("/ui/create-task")
    public String createTask() {
        return "forward:/create-task.html";
    }

    @GetMapping("/ui/tasks")
    public String tasks() {
        return "forward:/tasks.html";
    }
}

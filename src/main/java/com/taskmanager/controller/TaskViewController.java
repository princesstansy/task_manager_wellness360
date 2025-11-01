package com.taskmanager.controller;

import com.taskmanager.model.Task;
import com.taskmanager.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TaskViewController {

    @Autowired
    private TaskService taskService;

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "User";
    }

    @GetMapping("/")
    public String index(Model model) {
        String username = getCurrentUsername();
        model.addAttribute("tasks", taskService.getAllTasks(username));
        model.addAttribute("currentFilter", "");
        model.addAttribute("username", username);
        return "index";
    }

    @GetMapping("/filter")
    public String filterTasks(@RequestParam(required = false) String status,
                              @RequestParam(required = false) String filter,
                              Model model) {
        String username = getCurrentUsername();
        model.addAttribute("username", username);

        if ("due-today".equals(filter)) {
            model.addAttribute("tasks", taskService.getTasksDueToday(username));
            model.addAttribute("currentFilter", "due-today");
        } else if (status != null && !status.isEmpty()) {
            try {
                Task.TaskStatus taskStatus = Task.TaskStatus.valueOf(status.toUpperCase());
                model.addAttribute("tasks", taskService.getTasksByStatus(username, taskStatus));
                model.addAttribute("currentFilter", status);
            } catch (IllegalArgumentException e) {
                model.addAttribute("tasks", taskService.getAllTasks(username));
                model.addAttribute("currentFilter", "");
            }
        } else {
            model.addAttribute("tasks", taskService.getAllTasks(username));
            model.addAttribute("currentFilter", "");
        }

        return "index";
    }
}

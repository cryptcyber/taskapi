package com.dylej.taskapi.controller;

import com.dylej.taskapi.dto.TaskResponse;
import com.dylej.taskapi.dto.UpdateTaskRequest;
import com.dylej.taskapi.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final TaskService taskService;

    public AdminController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping({"/dashboard", ""})
    public String adminStatus() {
        return "Welcome to the Admin Dashboard!";
    }

    @GetMapping("/tasks")
    public List<TaskResponse> getAllTasks() {
        return taskService.findAllForAdministration();
    }

    @GetMapping("/tasks/{id}")
    public TaskResponse getTask(@PathVariable Long id) {
        return taskService.findByIdForAdministration(id);
    }

    @PutMapping("/tasks/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {
        return taskService.updateForAdministration(id, request);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteForAdministration(id);
    }
}

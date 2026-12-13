package com.dylej.taskapi.controller;

import com.dylej.taskapi.dto.CreateTaskRequest;
import com.dylej.taskapi.dto.TaskResponse;
import com.dylej.taskapi.dto.UpdateTaskRequest;
import com.dylej.taskapi.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }


    @GetMapping("/profile")
    public String profile() {
        return "Protected endpoint reached";
    }

    @GetMapping
    public List<TaskResponse> getAllTasks(
            @AuthenticationPrincipal UserDetails user) {
        return taskService.findAllForOwner(user.getUsername());
    }

    @GetMapping("/{id}")
    public TaskResponse getTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return taskService.findByIdForOwner(id, user.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return taskService.saveForOwner(request, user.getUsername());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        taskService.deleteForOwner(id, user.getUsername());
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return taskService.updateForOwner(id, request, user.getUsername());
    }
}
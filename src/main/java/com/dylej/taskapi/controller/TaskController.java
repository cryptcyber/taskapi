package com.dylej.taskapi.controller;

import com.dylej.taskapi.dto.CreateTaskRequest;
import com.dylej.taskapi.dto.TaskResponse;
import com.dylej.taskapi.dto.UpdateTaskRequest;
import com.dylej.taskapi.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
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
    public List<TaskResponse> getAllTasks() {
        return taskService.findAll();
    }

    @GetMapping("/{id}")
    @ResponseStatus (HttpStatus.FOUND)
    public TaskResponse getTask(@PathVariable Long id) {
        return taskService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@Valid@RequestBody CreateTaskRequest request) {
        return taskService.save(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        taskService.delete(id);
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {

        return taskService.update(id, request);
    }
}
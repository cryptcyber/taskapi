package com.dylej.taskapi.service;

import com.dylej.taskapi.dto.CreateTaskRequest;
import com.dylej.taskapi.dto.TaskResponse;
import com.dylej.taskapi.dto.UpdateTaskRequest;
import com.dylej.taskapi.entity.Task;
import com.dylej.taskapi.exception.ResourceNotFoundException;
import com.dylej.taskapi.mapper.TaskMapper;
import com.dylej.taskapi.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    public List<TaskResponse> findAll() {
        return taskRepository.findAll().stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public TaskResponse save(CreateTaskRequest request) {
        Task task = taskMapper.toEntity(request);
        return taskMapper.toResponse(taskRepository.save(task));
    }

    public TaskResponse findById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.toResponse(task);
    }

    public void delete(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }

    public TaskResponse update(Long id, UpdateTaskRequest request) {

        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));

        taskMapper.updateEntity(request, existingTask);

        return taskMapper.toResponse(taskRepository.save(existingTask));
    }
}
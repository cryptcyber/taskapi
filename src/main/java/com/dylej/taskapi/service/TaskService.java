package com.dylej.taskapi.service;

import com.dylej.taskapi.dto.CreateTaskRequest;
import com.dylej.taskapi.dto.TaskResponse;
import com.dylej.taskapi.dto.UpdateTaskRequest;
import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.entity.Task;
import com.dylej.taskapi.exception.ResourceNotFoundException;
import com.dylej.taskapi.mapper.TaskMapper;
import com.dylej.taskapi.repository.TaskRepository;
import com.dylej.taskapi.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
    }

    public List<TaskResponse> findAllForOwner(String username) {
        return taskRepository.findAllByOwner_Username(username).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public List<TaskResponse> findAllAccessibleBy(UserDetails actor) {
        return isAdministrator(actor)
                ? findAllForAdministration()
                : findAllForOwner(actor.getUsername());
    }

    public TaskResponse saveForOwner(CreateTaskRequest request, String username) {
        Task task = taskMapper.toEntity(request);
        AppUser owner = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found: " + username));
        task.setOwner(owner);
        return taskMapper.toResponse(taskRepository.save(task));
    }

    public TaskResponse findByIdForOwner(Long id, String username) {
        Task task = taskRepository.findByIdAndOwner_Username(id, username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.toResponse(task);
    }

    public TaskResponse findByIdAccessibleBy(Long id, UserDetails actor) {
        return isAdministrator(actor)
                ? findByIdForAdministration(id)
                : findByIdForOwner(id, actor.getUsername());
    }

    public void deleteForOwner(Long id, String username) {
        Task task = taskRepository.findByIdAndOwner_Username(id, username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }

    public void deleteAccessibleBy(Long id, UserDetails actor) {
        if (isAdministrator(actor)) {
            deleteForAdministration(id);
        } else {
            deleteForOwner(id, actor.getUsername());
        }
    }

    public TaskResponse updateForOwner(
            Long id, UpdateTaskRequest request, String username) {
        Task existingTask = taskRepository.findByIdAndOwner_Username(id, username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        taskMapper.updateEntity(request, existingTask);
        return taskMapper.toResponse(taskRepository.save(existingTask));
    }

    public TaskResponse updateAccessibleBy(
            Long id, UpdateTaskRequest request, UserDetails actor) {
        return isAdministrator(actor)
                ? updateForAdministration(id, request)
                : updateForOwner(id, request, actor.getUsername());
    }

    public List<TaskResponse> findAllForAdministration() {
        return taskRepository.findAll().stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public TaskResponse findByIdForAdministration(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.toResponse(task);
    }

    public void deleteForAdministration(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }

    public TaskResponse updateForAdministration(Long id, UpdateTaskRequest request) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id));
        taskMapper.updateEntity(request, existingTask);
        return taskMapper.toResponse(taskRepository.save(existingTask));
    }

    private boolean isAdministrator(UserDetails actor) {
        return actor.getAuthorities().stream()
                .anyMatch(authority ->
                        Role.ROLE_ADMIN.name().equals(authority.getAuthority()));
    }
}
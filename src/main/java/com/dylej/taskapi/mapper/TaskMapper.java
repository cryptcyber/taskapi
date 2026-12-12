package com.dylej.taskapi.mapper;

import com.dylej.taskapi.dto.CreateTaskRequest;
import com.dylej.taskapi.dto.TaskResponse;
import com.dylej.taskapi.dto.UpdateTaskRequest;
import com.dylej.taskapi.entity.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public Task toEntity(CreateTaskRequest request) {
        return Task.builder()
                .title(request.title())
                .description(request.description())
                .completed(false)
                .build();
    }

    public void updateEntity(UpdateTaskRequest request, Task task) {
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setCompleted(request.completed());
    }

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}

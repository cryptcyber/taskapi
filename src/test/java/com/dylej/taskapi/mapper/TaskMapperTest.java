package com.dylej.taskapi.mapper;

import com.dylej.taskapi.dto.CreateTaskRequest;
import com.dylej.taskapi.dto.TaskResponse;
import com.dylej.taskapi.dto.UpdateTaskRequest;
import com.dylej.taskapi.entity.Task;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TaskMapperTest {

    private final TaskMapper taskMapper = new TaskMapper();

    @Test
    void mapsCreateRequestWithoutPersistenceFields() {
        CreateTaskRequest request = new CreateTaskRequest(
                "Plan", "Plan the release");

        Task task = taskMapper.toEntity(request);

        assertNull(task.getId());
        assertNull(task.getCreatedAt());
        assertNull(task.getUpdatedAt());
        assertEquals("Plan", task.getTitle());
        assertEquals("Plan the release", task.getDescription());
    }

    @Test
    void updatesOnlyTaskFieldsAndMapsResponse() {
        Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
        Task task = Task.builder()
                .id(12L)
                .title("Old title")
                .description("Old description")
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();

        taskMapper.updateEntity(
                new UpdateTaskRequest("New title", "New description", true), task);

        TaskResponse response = taskMapper.toResponse(task);

        assertEquals(12L, response.id());
        assertEquals("New title", response.title());
        assertEquals("New description", response.description());
        assertEquals(true, response.completed());
        assertEquals(createdAt, response.createdAt());
        assertEquals(createdAt, response.updatedAt());
    }
}

package com.dylej.taskapi.dto;

public record UpdateTaskRequest(
        String title,
        String description,
        boolean completed
) {
}

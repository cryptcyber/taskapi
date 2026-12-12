package com.dylej.taskapi.dto;

public record CreateTaskRequest(
        String title,
        String description
) {
}

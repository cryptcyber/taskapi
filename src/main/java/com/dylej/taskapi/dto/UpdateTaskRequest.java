package com.dylej.taskapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTaskRequest(

        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
        String title,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        // Boolean allows validation to detect a missing or null value
        @NotNull(message = "Completed status is required")
        Boolean completed
) {
}

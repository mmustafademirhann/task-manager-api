package io.github.mmustafademirhann.taskmanager.dto;

import io.github.mmustafademirhann.taskmanager.model.TaskPriority;
import io.github.mmustafademirhann.taskmanager.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TaskRequest(

    @NotBlank(message = "title is required")
    @Size(max = 150, message = "title must be at most 150 chars")
    String title,

    @Size(max = 1000,
        message = "description must be at most 1000 chars")
    String description,

    @NotNull(message = "status is required")
    TaskStatus status,

    @NotNull(message = "priority is required")
    TaskPriority priority,

    LocalDate dueDate
) {
}

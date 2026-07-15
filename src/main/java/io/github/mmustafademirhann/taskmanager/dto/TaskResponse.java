package io.github.mmustafademirhann.taskmanager.dto;

import io.github.mmustafademirhann.taskmanager.model.Task;
import io.github.mmustafademirhann.taskmanager.model.TaskPriority;
import io.github.mmustafademirhann.taskmanager.model.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
    Long id,
    String title,
    String description,
    TaskStatus status,
    TaskPriority priority,
    LocalDate dueDate,
    Instant createdAt
) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getStatus(),
            task.getPriority(),
            task.getDueDate(),
            task.getCreatedAt());
    }
}

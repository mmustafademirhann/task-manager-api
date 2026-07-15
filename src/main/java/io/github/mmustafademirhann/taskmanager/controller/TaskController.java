package io.github.mmustafademirhann.taskmanager.controller;

import io.github.mmustafademirhann.taskmanager.dto.PageResponse;
import io.github.mmustafademirhann.taskmanager.dto.TaskRequest;
import io.github.mmustafademirhann.taskmanager.dto.TaskResponse;
import io.github.mmustafademirhann.taskmanager.model.TaskStatus;
import io.github.mmustafademirhann.taskmanager.model.User;
import io.github.mmustafademirhann.taskmanager.service
    .TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation
    .AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public PageResponse<TaskResponse> list(
            @AuthenticationPrincipal User owner,
            @RequestParam(required = false) TaskStatus status,
            @PageableDefault(size = 20, sort = "createdAt",
                direction = Sort.Direction.DESC) Pageable pageable) {
        return taskService.list(owner, status, pageable);
    }

    @GetMapping("/{id}")
    public TaskResponse get(
            @AuthenticationPrincipal User owner,
            @PathVariable Long id) {
        return taskService.get(owner, id);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(
            @AuthenticationPrincipal User owner,
            @Valid @RequestBody TaskRequest request) {
        TaskResponse response = taskService.create(owner, request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
    }

    @PutMapping("/{id}")
    public TaskResponse update(
            @AuthenticationPrincipal User owner,
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        return taskService.update(owner, id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User owner,
            @PathVariable Long id) {
        taskService.delete(owner, id);
        return ResponseEntity.noContent().build();
    }
}

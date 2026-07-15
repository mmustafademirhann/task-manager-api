package io.github.mmustafademirhann.taskmanager.service;

import io.github.mmustafademirhann.taskmanager.dto.PageResponse;
import io.github.mmustafademirhann.taskmanager.dto.TaskRequest;
import io.github.mmustafademirhann.taskmanager.dto.TaskResponse;
import io.github.mmustafademirhann.taskmanager.exception
    .NotFoundException;
import io.github.mmustafademirhann.taskmanager.model.Task;
import io.github.mmustafademirhann.taskmanager.model.TaskStatus;
import io.github.mmustafademirhann.taskmanager.model.User;
import io.github.mmustafademirhann.taskmanager.repository
    .TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> list(
            User owner, TaskStatus status, Pageable pageable) {
        Page<Task> page = status == null
            ? taskRepository.findByOwnerId(owner.getId(), pageable)
            : taskRepository.findByOwnerIdAndStatus(
                owner.getId(), status, pageable);
        return PageResponse.from(page.map(TaskResponse::from));
    }

    @Transactional(readOnly = true)
    public TaskResponse get(User owner, Long id) {
        return TaskResponse.from(findOwned(owner, id));
    }

    @Transactional
    public TaskResponse create(User owner, TaskRequest request) {
        Task task = Task.builder()
            .title(request.title())
            .description(request.description())
            .status(request.status())
            .priority(request.priority())
            .dueDate(request.dueDate())
            .owner(owner)
            .build();
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(
            User owner, Long id, TaskRequest request) {
        Task task = findOwned(owner, id);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(User owner, Long id) {
        taskRepository.delete(findOwned(owner, id));
    }

    /**
     * Looks a task up by id scoped to its owner, so users can
     * never read or modify someone else's tasks. A foreign id
     * yields 404 rather than 403 to avoid leaking existence.
     */
    private Task findOwned(User owner, Long id) {
        return taskRepository
            .findByIdAndOwnerId(id, owner.getId())
            .orElseThrow(() -> new NotFoundException(
                "Task not found: " + id));
    }
}

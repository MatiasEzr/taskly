package com.matias.taskly.controller;

import com.matias.taskly.dto.task.*;
import com.matias.taskly.mapper.TaskMapper;
import com.matias.taskly.model.Task;
import com.matias.taskly.security.userdetails.SecurityUser;
import com.matias.taskly.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(
            TaskService taskService,
            TaskMapper taskMapper
    ) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    /**
     * Returns one task belonging to the authenticated user.
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> getTask(
            @AuthenticationPrincipal SecurityUser principal,
            @PathVariable Long taskId
    ) {
        Task task = taskService.findTaskForUser(
                getAuthenticatedUserId(principal),
                taskId
        );

        return ResponseEntity.ok(
                taskMapper.toResponseDTO(task)
        );
    }

    /**
     * Returns a paginated list of tasks belonging to
     * the authenticated user.
     */
    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> getMyTasks(
            @AuthenticationPrincipal SecurityUser principal,
            @RequestParam(defaultValue = "0") int page
    ) {
        Page<TaskResponseDTO> response = taskService
                .findTasksByUserId(
                        getAuthenticatedUserId(principal),
                        page
                )
                .map(taskMapper::toResponseDTO);

        return ResponseEntity.ok(response);
    }

    /**
     * Creates a new task for the authenticated user.
     */
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @AuthenticationPrincipal SecurityUser principal,
            @Valid @RequestBody TaskCreateRequestDTO dto
    ) {
        Task task = taskMapper.createDtoToEntity(dto);

        Task createdTask = taskService.createTask(
                task,
                getAuthenticatedUserId(principal)
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(taskMapper.toResponseDTO(createdTask));
    }

    /**
     * Completely replaces the editable fields of a task.
     *
     * Ownership is checked before the mapper modifies the entity.
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @AuthenticationPrincipal SecurityUser principal,
            @Valid @RequestBody TaskReplaceRequestDTO dto,
            @PathVariable Long taskId
    ) {
        Task existingTask = taskService.findTaskForUser(
                getAuthenticatedUserId(principal),
                taskId
        );

        taskMapper.replaceEntityFromDto(
                dto,
                existingTask
        );

        Task updatedTask = taskService.updateTask(existingTask);

        return ResponseEntity.ok(
                taskMapper.toResponseDTO(updatedTask)
        );
    }

    /**
     * Changes only the completed state of a task belonging
     * to the authenticated user.
     */
    @PatchMapping("/{taskId}/complete")
    public ResponseEntity<TaskResponseDTO> setCompleted(
            @AuthenticationPrincipal SecurityUser principal,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskCompletionRequestDTO dto
    ) {
        if (dto.completed() == null) {
            return ResponseEntity.badRequest().build();
        }

        Task updatedTask = taskService.setCompleted(
                getAuthenticatedUserId(principal),
                taskId,
                dto.completed()
        );

        return ResponseEntity.ok(
                taskMapper.toResponseDTO(updatedTask)
        );
    }

    /**
     * Partially updates a task belonging to
     * the authenticated user.
     */
    @PatchMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> patchTask(
            @AuthenticationPrincipal SecurityUser principal,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskPatchRequestDTO dto
    ) {
        Task existingTask = taskService.findTaskForUser(
                getAuthenticatedUserId(principal),
                taskId
        );

        taskMapper.patchEntityFromDto(
                dto,
                existingTask
        );

        Task updatedTask = taskService.updateTask(existingTask);

        return ResponseEntity.ok(
                taskMapper.toResponseDTO(updatedTask)
        );
    }

    /**
     * Deletes one task belonging to the authenticated user.
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @AuthenticationPrincipal SecurityUser principal,
            @PathVariable Long taskId
    ) {
        taskService.deleteTask(
                getAuthenticatedUserId(principal),
                taskId
        );

        return ResponseEntity.noContent().build();
    }

    /**
     * Extracts Taskly's user id from the authenticated principal.
     *
     * Controller knows about SecurityUser.
     * TaskService only receives the user id it needs.
     */
    private Long getAuthenticatedUserId(SecurityUser principal) {
        return principal.getUser().getId();
    }
}
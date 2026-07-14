package com.matias.taskly.controller;

import com.matias.taskly.dto.task.*;
import com.matias.taskly.mapper.TaskMapper;
import com.matias.taskly.model.Task;
import com.matias.taskly.model.User;
import com.matias.taskly.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    /**
     * Retrieves a task by its identifier.
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> getTask(@AuthenticationPrincipal User authenticatedUser, @PathVariable Long taskId) {
        Task task = taskService.findOwnedTask(authenticatedUser.getId(), taskId);

        return ResponseEntity.ok(taskMapper.toResponseDTO(task));
    }


    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> getMyTasks(
            @AuthenticationPrincipal User authenticatedUser,
            @RequestParam(defaultValue = "0") int page
    ) {
        Page<TaskResponseDTO> response = taskService
                .findTasksByUserId(
                        authenticatedUser.getId(),
                        page
                )
                .map(taskMapper::toResponseDTO);

        return ResponseEntity.ok(response);
    }



    /**
     * Creates a new task for a user.
     *
     * Maps incoming DTO to entity, delegates creation to the service
     * and returns the persisted task as a response DTO.
     *
     * @param dto incoming request data
     * @return created task with HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@AuthenticationPrincipal User authenticatedUser, @Valid @RequestBody TaskCreateRequestDTO dto) {
        Long authenticatedUserId= authenticatedUser.getId();
        Task createdTask = taskService.createTask(taskMapper.createDtoToEntity(dto), authenticatedUserId);



        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(taskMapper.toResponseDTO(createdTask));
    }


    /**
     * Updates an existing task using the fields received in the request body.
     *
     * The mapper applies the changes to the existing entity, avoiding direct
     * exposure of the entity model in the API contract.
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @AuthenticationPrincipal User authenticatedUser,
            @Valid @RequestBody TaskReplaceRequestDTO dto,
            @PathVariable Long taskId
    ) {
        Task existingTask = taskService.findOwnedTask(authenticatedUser.getId(), taskId);

        taskMapper.replaceEntityFromDto(dto, existingTask);

        Task updatedTask = taskService.updateTask(existingTask);

        return ResponseEntity.ok(taskMapper.toResponseDTO(updatedTask));
    }


    /**
     * Updates only the completed status of a task.
     *
     * Expected request body:
     * {
     *   "completed": true
     * }
     */
    @PatchMapping("/{taskId}/complete")
    public ResponseEntity<TaskResponseDTO> setCompleted(
            @AuthenticationPrincipal  User authenticatedUser,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskCompletionRequestDTO dto
            ) {
        Boolean completed = dto.completed();

        if (completed == null) {
            return ResponseEntity.badRequest().build();
        }

        Task updatedTask = taskService.setCompleted(authenticatedUser.getId(), completed, taskId);

        return ResponseEntity.ok(taskMapper.toResponseDTO(updatedTask));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> patchTask(
            @AuthenticationPrincipal User authenticatedUser,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskPatchRequestDTO dto
    ) {
        Task existingTask = taskService.findOwnedTask(authenticatedUser.getId(), taskId);

        taskMapper.patchEntityFromDto(dto, existingTask);

        Task updatedTask = taskService.updateTask(existingTask);

        return ResponseEntity.ok(taskMapper.toResponseDTO(updatedTask));
    }



    /**
     * Deletes a task by its identifier.
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@AuthenticationPrincipal User authenticatedUser, @PathVariable Long taskId) {
        taskService.deleteTask(authenticatedUser.getId(), taskId);

        return ResponseEntity.noContent().build();
    }





}
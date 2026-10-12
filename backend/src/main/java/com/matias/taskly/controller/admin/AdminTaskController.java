package com.matias.taskly.controller.admin;

import com.matias.taskly.dto.task.TaskResponseDTO;
import com.matias.taskly.mapper.TaskMapper;
import com.matias.taskly.model.Task;
import com.matias.taskly.service.TaskService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users/{userId}/tasks")
@PreAuthorize("hasRole('ADMIN')")
public class AdminTaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public AdminTaskController(
            TaskService taskService,
            TaskMapper taskMapper
    ) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    /**
     * Returns the tasks belonging to the specified user.
     *
     * userId identifies the target user.
     * The authenticated user is the ADMIN performing the operation.
     */
    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> getTasksByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page
    ) {
        Page<TaskResponseDTO> response = taskService
                .findTasksByUserId(userId, page)
                .map(taskMapper::toResponseDTO);

        return ResponseEntity.ok(response);
    }
}
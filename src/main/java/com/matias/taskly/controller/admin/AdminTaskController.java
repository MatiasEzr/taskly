package com.matias.taskly.controller.admin;

import com.matias.taskly.dto.task.TaskResponseDTO;
import com.matias.taskly.mapper.TaskMapper;
import com.matias.taskly.model.Task;
import com.matias.taskly.service.TaskService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/tasks")
public class AdminTaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public AdminTaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;

    }


    @GetMapping("{userId}")
    public ResponseEntity<Page<TaskResponseDTO>> getListTasksByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page
    ) {

        Page<Task> tasksByUser = taskService.findTasksByUserId(userId, page);

        Page<TaskResponseDTO> response = tasksByUser.map(taskMapper::toResponseDTO);

        return ResponseEntity.ok(response);
    }

}

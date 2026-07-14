package com.matias.taskly.service;

import com.matias.taskly.config.TaskProperties;
import com.matias.taskly.exceptions.TaskNotFoundException;
import com.matias.taskly.exceptions.UserNotFoundException;
import com.matias.taskly.model.Task;
import com.matias.taskly.model.User;
import com.matias.taskly.repository.TaskRepository;
import com.matias.taskly.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskProperties taskProperties;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository, TaskProperties taskProperties) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskProperties = taskProperties;
    }

    /**
     * Creates a new task.
     *
     * Business rules:
     * - The associated user must exist.
     * - We should associate a task with the user
     *
     * @param task entity to persist
     * @return saved task
     * @throws TaskNotFoundException if user does not exist
     */
    public Task createTask(
            Task task,
            Long authenticatedUserId
    ) {
        User authenticatedUser = userRepository
                .findById(authenticatedUserId)
                .orElseThrow(
                        () -> new UserNotFoundException(authenticatedUserId)
                );

        task.setUser(authenticatedUser);

        return taskRepository.save(task);
    }

    /**
     * Updates an existing task.
     *
     * Assumption:
     * - The task was already validated (exists) before calling this method.
     * - The entity is already modified (e.g., via mapper).
     *
     * @param task entity to update
     * @return updated task
     */
    public Task updateTask(Task task){
        return taskRepository.save(task);
    }

    /**
     * Deletes a task by id.
     *
     * Note:
     * - This method validate task existence.
     *
     * @param userId user identifier
     * @param taskId task identifier
     */
    public void deleteTask(Long userId, Long taskId) {
        // Validate task existence before deleting
        if (!taskRepository.existsByIdAndUser_Id(taskId, userId)) {
            throw new TaskNotFoundException(taskId);
        }

        taskRepository.deleteByIdAndUser_Id(taskId, userId);
    }


    public Task setCompleted(
            Long taskId,
            Boolean completed,
            Long authenticatedUserId
    ) {
        Task task = findOwnedTask(
                taskId,
                authenticatedUserId
        );

        task.setCompleted(completed);

        if (Boolean.TRUE.equals(completed)) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }

        return taskRepository.save(task);
    }

    /**
     * Retrieves a task by id.
     *
     * Business rule:
     * - The task must exist.
     *
     * @param authenticatedUserId user identifier
     * @param taskId task identifier
     * @return found task
     * @throws TaskNotFoundException if task does not exist
     */
    public Task findOwnedTask(Long authenticatedUserId, Long taskId) {
        return taskRepository.findByIdAndUser_Id(taskId, authenticatedUserId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }


    /**
     * Gets a paginated page of tasks by user id.
     *
     * Business rules:
     * - The associated user must exist.
     * - The page size is configured through TaskProperties.
     *
     * @param userId user identifier
     * @param page page number requested by the client
     * @return paginated tasks from user id
     * @throws UserNotFoundException if user does not exist
     */

    public Page<Task> findTasksByUserId(Long userId, int page) {

        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        int safePage = Math.max(page, 0);

        Pageable pageable = PageRequest.of(
                safePage,
                taskProperties.getPageSize()
        );

        return taskRepository.findByUser_Id(userId, pageable);
    }



}
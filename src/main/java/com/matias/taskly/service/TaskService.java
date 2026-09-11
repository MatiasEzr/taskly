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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskProperties taskProperties;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskProperties taskProperties
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskProperties = taskProperties;
    }

    /**
     * Creates a task for the specified user.
     *
     * The Service does not care whether userId came from:
     * - the authenticated principal, or
     * - an administrative operation.
     */
    @Transactional
    public Task createTask(
            Task task,
            Long userId
    ) {
        User user = findUserById(userId);

        task.setUser(user);

        return taskRepository.save(task);
    }

    /**
     * Persists changes made to a previously loaded Task.
     *
     * The caller must first load the entity through
     * findTaskForUser() so ownership has already been validated.
     */
    @Transactional
    public Task updateTask(Task task) {
        return taskRepository.save(task);
    }

    /**
     * Deletes a task only when it belongs to the specified user.
     */
    @Transactional
    public void deleteTask(
            Long userId,
            Long taskId
    ) {
        if (!taskRepository.existsByIdAndUser_Id(taskId, userId)) {
            throw new TaskNotFoundException(taskId);
        }

        taskRepository.deleteByIdAndUser_Id(
                taskId,
                userId
        );
    }

    /**
     * Changes the completed state of a task belonging
     * to the specified user.
     */
    @Transactional
    public Task setCompleted(
            Long userId,
            Long taskId,
            Boolean completed
    ) {
        Task task = findTaskForUser(
                userId,
                taskId
        );

        task.setCompleted(completed);

        if (Boolean.TRUE.equals(completed)) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }

        /*
         * The Task was loaded inside this transaction.
         * JPA dirty checking will persist these modifications.
         */
        return task;
    }

    /**
     * Finds a task only when it belongs to the specified user.
     *
     * Querying by taskId + userId enforces ownership without first
     * loading a task that belongs to another user.
     */
    @Transactional(readOnly = true)
    public Task findTaskForUser(
            Long userId,
            Long taskId
    ) {
        return taskRepository
                .findByIdAndUser_Id(taskId, userId)
                .orElseThrow(
                        () -> new TaskNotFoundException(taskId)
                );
    }

    /**
     * Returns a paginated page of tasks belonging
     * to the specified user.
     */
    @Transactional(readOnly = true)
    public Page<Task> findTasksByUserId(
            Long userId,
            int page
    ) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }

        int safePage = Math.max(page, 0);

        PageRequest pageRequest = PageRequest.of(
                safePage,
                taskProperties.getPageSize()
        );

        return taskRepository.findByUser_Id(
                userId,
                pageRequest
        );
    }

    /**
     * Loads a User when the full entity is required.
     */
    private User findUserById(Long userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(
                        () -> new UserNotFoundException(userId)
                );
    }
}
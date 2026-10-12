package com.matias.taskly.service;

import com.matias.taskly.config.TaskProperties;
import com.matias.taskly.exceptions.UserNotFoundException;
import com.matias.taskly.model.User;
import com.matias.taskly.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    /*
     * Currently TaskProperties contains the configured page size.
     *
     * Later it would be cleaner to move this value to a shared
     * pagination configuration if both Users and Tasks use it.
     */
    private final TaskProperties taskProperties;

    public UserService(
            UserRepository userRepository,
            TaskProperties taskProperties
    ) {
        this.userRepository = userRepository;
        this.taskProperties = taskProperties;
    }

    /**
     * Finds any User by id.
     *
     * The Service does not care whether the caller is:
     * - the authenticated user,
     * - an administrator,
     * - another internal service.
     *
     * Authorization belongs elsewhere.
     */
    @Transactional(readOnly = true)
    public User findUserById(Long userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(
                        () -> new UserNotFoundException(userId)
                );
    }

    /**
     * Returns a paginated list of users.
     *
     * Authorization is handled by the endpoint that exposes
     * this operation.
     */
    @Transactional(readOnly = true)
    public Page<User> findAllUsers(int page) {
        int safePage = Math.max(page, 0);

        PageRequest pageRequest = PageRequest.of(
                safePage,
                taskProperties.getPageSize()
        );

        return userRepository.findAll(pageRequest);
    }
}
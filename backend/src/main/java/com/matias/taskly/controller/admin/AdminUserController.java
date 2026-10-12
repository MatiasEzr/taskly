package com.matias.taskly.controller.admin;

import com.matias.taskly.dto.user.UserResponseDTO;
import com.matias.taskly.mapper.UserMapper;
import com.matias.taskly.model.User;
import com.matias.taskly.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public AdminUserController(
            UserService userService,
            UserMapper userMapper
    ) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    /**
     * Returns a paginated list of users.
     */
    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getUsers(
            @RequestParam(defaultValue = "0") int page
    ) {
        Page<UserResponseDTO> response = userService
                .findAllUsers(page)
                .map(userMapper::toUserResponseDTO);

        return ResponseEntity.ok(response);
    }

    /**
     * Returns one user by id.
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getUser(
            @PathVariable Long userId
    ) {
        User user = userService.findUserById(userId);

        return ResponseEntity.ok(
                userMapper.toUserResponseDTO(user)
        );
    }
}
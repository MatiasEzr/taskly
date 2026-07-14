package com.matias.taskly.controller.admin;

import com.matias.taskly.dto.user.UserResponseDTO;
import com.matias.taskly.mapper.UserMapper;
import com.matias.taskly.model.User;
import com.matias.taskly.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {


    UserService userService;
    UserMapper  userMapper;

    public AdminUserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }


    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getUsers(
            @RequestParam(defaultValue = "0") int page
    ) {
        // Obtener una página de entidades User.
        Page<User> userPage = userService.findAllUsersForAdmin(page);

        // Convertir las entidades User en DTO.
        Page<UserResponseDTO> userDTOPage = userPage.map(userMapper::toUserResponseDTO);

        // Responder con HTTP 200.
        return ResponseEntity.ok(userDTOPage);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getUser(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                userMapper.toUserResponseDTO(userService.findUserById(userId))
        );
    }
}

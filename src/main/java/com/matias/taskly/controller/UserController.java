package com.matias.taskly.controller;

import com.matias.taskly.dto.user.UserResponseDTO;
import com.matias.taskly.mapper.UserMapper;
import com.matias.taskly.security.userdetails.SecurityUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * Returns the currently authenticated Taskly user.
     *
     * The JWT filter already loaded SecurityUser into SecurityContext,
     * so there is no need to query the database again only to know
     * which user is making this request.
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(
            @AuthenticationPrincipal SecurityUser principal
    ) {
        return ResponseEntity.ok(
                userMapper.toUserResponseDTO(
                        principal.getUser()
                )
        );
    }
}






/*
@AuthenticationPrincipal User authenticatedUser
Sirve para obtener el usuario que ha sido autenticado en el SecurityContext
Sus datos han sido cargados gracias a haber definido un UserDetails donde Spring puede buscar en la base de datos el usuario
    Es mejor usarlo por parametro que iniciar un securityContextHolder.getContext().getAuthentication() porque es más limpio y Spring se encarga de inyectar el usuario autenticado
 */




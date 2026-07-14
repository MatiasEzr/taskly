package com.matias.taskly.controller;

import com.matias.taskly.dto.user.UserResponseDTO;
import com.matias.taskly.mapper.UserMapper;
import com.matias.taskly.model.User;
import com.matias.taskly.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {


    private final UserService userService;
    private final UserMapper userMapper;

    @Autowired
    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    /**
     * Devuelve los datos del usuario autenticado a partir del JWT.
     *
     * Se usa principalmente después del login con Google OAuth2:
     * el frontend recibe solo el token en la URL, llama a este endpoint
     * con ese token en el header Authorization, y obtiene el id, email
     * y nickname para completar el objeto de usuario en memoria.
     *
     * en JwtService — el subject del JWT es el email del usuario.
     */

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(
            @AuthenticationPrincipal User authenticatedUser
    ) {
        return ResponseEntity.ok(
                userMapper.toUserResponseDTO(authenticatedUser)
        );
    }












/*
@AuthenticationPrincipal User authenticatedUser
Sirve para obtener el usuario que ha sido autenticado en el SecurityContext
Sus datos han sido cargados gracias a haber definido un UserDetails donde Spring puede buscar en la base de datos el usuario
 */



}

package com.matias.taskly.controller;

import com.matias.taskly.dto.user.AuthResponseDTO;
import com.matias.taskly.dto.user.LoginRequestDTO;
import com.matias.taskly.dto.user.RegisterUserRequestDTO;
import com.matias.taskly.mapper.UserMapper;
import com.matias.taskly.model.User;
import com.matias.taskly.security.JwtService;
import com.matias.taskly.service.AuthService;
import com.matias.taskly.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    public AuthController(
            UserService userService,
            UserMapper userMapper,
            JwtService jwtService,
            AuthService authService
    ) {
        this.authService = authService;
        this.userService = userService;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO loginRequestDTO
    ) {
        User user = authService.loginUser(
                loginRequestDTO.email(),
                loginRequestDTO.password()
        );

        String token = jwtService.generateToken(user.getEmail());

        AuthResponseDTO response = new AuthResponseDTO(
                user.getId(),
                user.getNickname(),
                user.getEmail(),
                token,
                user.getRole()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> registerUser(
            @Valid @RequestBody RegisterUserRequestDTO registerUserRequestDTO
    ) {
        User user = userMapper.toEntity(registerUserRequestDTO);
        User saved = authService.registerUser(user);

        String token = jwtService.generateToken(saved.getEmail());

        AuthResponseDTO response = new AuthResponseDTO(
                saved.getId(),
                saved.getNickname(),
                saved.getEmail(),
                token,
                saved.getRole()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}

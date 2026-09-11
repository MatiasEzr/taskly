package com.matias.taskly.controller;

import com.matias.taskly.dto.user.AuthResponseDTO;
import com.matias.taskly.dto.user.LoginRequestDTO;
import com.matias.taskly.dto.user.RegisterUserRequestDTO;
import com.matias.taskly.mapper.UserMapper;
import com.matias.taskly.model.User;
import com.matias.taskly.security.JwtService;
import com.matias.taskly.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    public AuthController(
            AuthService authService,
            UserMapper userMapper,
            JwtService jwtService
    ) {
        this.authService = authService;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
    }

    /**
     * Handles the HTTP login request.
     *
     * AuthService performs authentication and, once it succeeds,
     * the Controller creates the token returned to the client.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dto
    ) {
        User user = authService.loginUser(
                dto.email(),
                dto.password()
        );

        String token =
                jwtService.generateToken(user.getEmail());

        return ResponseEntity.ok(
                createAuthResponse(user, token)
        );
    }

    /**
     * Handles local account registration.
     *
     * The Controller converts the HTTP DTO into a domain User,
     * delegates persistence to AuthService and returns a JWT
     * so the new account starts already authenticated.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> registerUser(
            @Valid @RequestBody RegisterUserRequestDTO dto
    ) {
        User user =
                userMapper.toEntity(dto);

        User savedUser =
                authService.registerUser(user);

        String token =
                jwtService.generateToken(savedUser.getEmail());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        createAuthResponse(
                                savedUser,
                                token
                        )
                );
    }

    /**
     * Builds the authentication response returned after login/register.
     *
     * It belongs here because AuthResponseDTO is part of the HTTP API
     * and combines User data with the generated JWT.
     */
    private AuthResponseDTO createAuthResponse(
            User user,
            String token
    ) {
        return new AuthResponseDTO(
                user.getId(),
                user.getNickname(),
                user.getEmail(),
                token,
                user.getRole()
        );
    }
}
package com.matias.taskly.dto.user;

public record UpdateUserDTO(
        String nickname,
        String email,
        String password,
        String dateOfBirth
) {}

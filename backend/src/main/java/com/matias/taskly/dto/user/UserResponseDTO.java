package com.matias.taskly.dto.user;

import java.time.LocalDate;

public record UserResponseDTO(
        Long id,
        String nickname,
        String email,
        LocalDate dateOfBirth,
        String role
) {
}

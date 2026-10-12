package com.matias.taskly.dto.user;

public record AuthResponseDTO(
        Long id,
        String nickname,
        String email,
        String token,
        String role
) {
}

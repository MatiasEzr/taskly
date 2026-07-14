package com.matias.taskly.dto.task;

import jakarta.validation.constraints.NotNull;

public record TaskCompletionRequestDTO(
        @NotNull Boolean completed
) {
}
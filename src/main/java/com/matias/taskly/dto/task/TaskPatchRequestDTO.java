package com.matias.taskly.dto.task;

import com.matias.taskly.model.Priority;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TaskPatchRequestDTO(
        String title,
        @Size(max = 255) String description,
        Priority priority,
        LocalDateTime dateLimit
) {}

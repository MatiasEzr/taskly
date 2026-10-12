package com.matias.taskly.dto.holiday;

import java.time.LocalDate;

public record HolidayResponseDTO(
        LocalDate date,
        String name,
        String type
) {
}

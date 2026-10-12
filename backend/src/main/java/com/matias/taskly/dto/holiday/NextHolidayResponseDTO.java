package com.matias.taskly.dto.holiday;

import java.time.LocalDate;

public record NextHolidayResponseDTO(
        LocalDate date,
        String name,
        String type,
        long daysUntil
) {
}

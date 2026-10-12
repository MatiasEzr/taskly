package com.matias.taskly.integration.argentinadatos.dto;

import java.time.LocalDate;

public record ArgentinaHolidayApiDTO(
        LocalDate fecha,
        String tipo,
        String nombre
) {}

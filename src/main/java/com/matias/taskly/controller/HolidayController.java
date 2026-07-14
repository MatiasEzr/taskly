package com.matias.taskly.controller;

import com.matias.taskly.dto.holiday.HolidayResponseDTO;
import com.matias.taskly.dto.holiday.NextHolidayResponseDTO;
import com.matias.taskly.service.HolidayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/holidays")
public class HolidayController {

    private final HolidayService holidayService;

    public HolidayController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @GetMapping("/ar")
    public ResponseEntity<List<HolidayResponseDTO>> getArgentineHolidays(
            @RequestParam(required = false) Integer year
    ) {
        return ResponseEntity.ok(holidayService.getArgentineHolidays(year));
    }

    @GetMapping("/ar/next")
    public ResponseEntity<NextHolidayResponseDTO> getNextArgentineHoliday() {
        return holidayService.getNextArgentineHoliday()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
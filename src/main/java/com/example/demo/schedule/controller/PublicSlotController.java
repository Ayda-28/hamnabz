package com.example.demo.schedule.controller;

import com.example.demo.schedule.dto.SlotResponse;
import com.example.demo.schedule.service.TimeSlotService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/public/doctors")
public class PublicSlotController {

    private final TimeSlotService timeSlotService;

    public PublicSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @Operation(summary = "زمان‌های آزاد پزشک", description = "زمان‌های آزاد آینده‌ی پزشک مشخص‌شده را برمی‌گرداند. نیازی به ورود ندارد.")
    @GetMapping("/{doctorId}/slots")
    public ResponseEntity<List<SlotResponse>> slots(@PathVariable Long doctorId) {
        return ResponseEntity.ok(
                timeSlotService.getPublicSlots(doctorId).stream()
                        .map(SlotResponse::from)
                        .toList());
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.schedule.entity.TimeSlot;
import com.example.demo.schedule.service.TimeSlotService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/slots")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    public TimeSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @PostMapping("/doctor/{doctorId}/generate")
    public ResponseEntity<?> generateSlots(@PathVariable Long doctorId, @RequestBody TimeSlotGenerateRequest request) {
        List<TimeSlot> slots = timeSlotService.generateSlots(doctorId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "زمان‌ها با موفقیت ثبت شدند",
                "count", slots.size()
        ));
    }

    @PostMapping("/doctor/{doctorId}/leave")
    public ResponseEntity<?> addLeave(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        timeSlotService.addLeave(doctorId, startDate, endDate);
        return ResponseEntity.ok(Map.of("message", "مرخصی ثبت شد و زمان‌های آن بازه مسدود شدند"));
    }

    @GetMapping("/doctor/{doctorId}/available")
    public ResponseEntity<List<TimeSlot>> getAvailableSlots(@PathVariable Long doctorId) {
        return ResponseEntity.ok(timeSlotService.getAvailableSlotsForDoctor(doctorId));
    }
}
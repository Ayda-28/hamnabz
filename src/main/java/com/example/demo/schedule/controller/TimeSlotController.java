/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.entity.TimeSlot;
import com.example.demo.schedule.service.TimeSlotService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/slots")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    public TimeSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    // ۱. ثبت زمان جدید (مخصوص پزشک)
    @PostMapping("/doctor/{doctorId}")
    public ResponseEntity<?> createSlot(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startAt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endAt) {
        try {
            TimeSlot slot = timeSlotService.createTimeSlot(doctorId, startAt, endAt);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "زمان با موفقیت ثبت شد",
                    "slotId", slot.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ۲. دریافت زمان‌های آزاد یک پزشک (برای بیماران)
    @GetMapping("/doctor/{doctorId}/available")
    public ResponseEntity<List<TimeSlot>> getAvailableSlots(@PathVariable Long doctorId) {
        List<TimeSlot> slots = timeSlotService.getAvailableSlotsForDoctor(doctorId);
        return ResponseEntity.ok(slots);
    }
}
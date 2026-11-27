/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.dto.SlotResponse;
import com.example.demo.schedule.service.TimeSlotService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/doctors")
public class PublicSlotController {

    private final TimeSlotService timeSlotService;

    public PublicSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @GetMapping("/{doctorId}/slots")
    public List<SlotResponse> slots(@PathVariable Long doctorId) {
        LocalDateTime now = LocalDateTime.now();
        return timeSlotService.getAvailableSlotsForDoctor(doctorId).stream()
                .filter(s -> s.getStartAt().isAfter(now))
                .map(SlotResponse::from)
                .toList();
    }
}
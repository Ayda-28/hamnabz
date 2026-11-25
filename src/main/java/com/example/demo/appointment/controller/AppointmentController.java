/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.appointment.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.appointment.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // حالا فقط به slotId نیاز داریم. patientId از توکن گرفته می‌شود.
    public static class BookRequest {
        public Long slotId;
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(@RequestBody BookRequest request, Authentication authentication) {
        try {
            // استخراج آیدی کاربر مستقیماً از توکن JWT
            // چون در CustomUserDetailsService، نام کاربری را برابر با ID گذاشتیم
            Long userId = Long.parseLong(authentication.getName()); 
            
            String result = appointmentService.bookAppointment(userId, request.slotId);
            
            return ResponseEntity.ok(Map.of("message", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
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
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // یک کلاس کوچک برای دریافت اطلاعات از فرانت‌اند
    public static class BookRequest {
        public Long patientId;
        public Long slotId;
        public String createdBy;
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(@RequestBody BookRequest request) {
        try {
            String result = appointmentService.bookAppointment(
                    request.patientId, 
                    request.slotId, 
                    request.createdBy
            );
            return ResponseEntity.ok(Map.of("message", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
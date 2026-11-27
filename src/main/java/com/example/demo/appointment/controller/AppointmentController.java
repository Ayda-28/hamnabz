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
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/patients/me/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    public static class BookRequest {

        public Long slotId;
    }

    @PostMapping
    public ResponseEntity<?> bookAppointment(@RequestBody BookRequest request, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            String result = appointmentService.bookAppointment(userId, request.slotId);
            return ResponseEntity.ok(Map.of("message", result));
        } catch (org.springframework.orm.ObjectOptimisticLockingFailureException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "این زمان همین الان توسط فرد دیگری رزرو شد. زمان دیگری انتخاب کنید."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

package com.example.demo.appointment.controller;

import com.example.demo.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients/me/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    public static class BookRequest {
        @NotNull(message = "شناسه زمان الزامی است")
        public Long slotId;
    }

    @PostMapping
    public ResponseEntity<?> bookAppointment(@Valid @RequestBody BookRequest request, Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        String result = appointmentService.bookAppointment(userId, request.slotId);
        return ResponseEntity.ok(Map.of("message", result));
    }
}
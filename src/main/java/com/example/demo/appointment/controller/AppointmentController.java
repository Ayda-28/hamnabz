package com.example.demo.appointment.controller;

import com.example.demo.appointment.service.AppointmentService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;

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

    @Operation(summary = "رزرو نوبت", description = "یکی از زمان‌های آزاد پزشک را برای بیمار جاری رزرو می‌کند. رزرو هم‌زمان یک زمان فقط یک‌بار موفق است.")
    @PostMapping
    public ResponseEntity<?> bookAppointment(@RequestBody BookRequest request, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            String result = appointmentService.bookAppointment(userId, request.slotId);
            return ResponseEntity.ok(Map.of("message", result));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "این زمان همین الان توسط فرد دیگری رزرو شد. زمان دیگری انتخاب کنید."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
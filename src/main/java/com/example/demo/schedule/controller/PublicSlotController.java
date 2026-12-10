package com.example.demo.schedule.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.schedule.dto.SlotResponse;
import com.example.demo.schedule.service.TimeSlotService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/public/doctors")
public class PublicSlotController {

    private final TimeSlotService timeSlotService;
    private final DoctorRepository doctorRepository;

    public PublicSlotController(TimeSlotService timeSlotService,
                                DoctorRepository doctorRepository) {
        this.timeSlotService = timeSlotService;
        this.doctorRepository = doctorRepository;
    }

    @Operation(summary = "زمان‌های آزاد پزشک", description = "زمان‌های آزاد آینده‌ی پزشک مشخص‌شده را برمی‌گرداند. نیازی به ورود ندارد.")
    @GetMapping("/{doctorId}/slots")
    public ResponseEntity<List<SlotResponse>> slots(@PathVariable Long doctorId) {
        // NFR-22: پزشک غیرتأییدشده (PENDING/REJECTED/INACTIVE) لیست خالی می‌گیرد
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null || doctor.getApprovalStatus() != ApprovalStatus.APPROVED) {
            return ResponseEntity.ok(List.of());
        }

        // فیلتر اسلات‌های گذشته
        LocalDateTime now = LocalDateTime.now();
        return ResponseEntity.ok(
                timeSlotService.getAvailableSlotsForDoctor(doctorId).stream()
                        .filter(s -> s.getStartAt().isAfter(now))
                        .map(SlotResponse::from)
                        .toList());
    }
}
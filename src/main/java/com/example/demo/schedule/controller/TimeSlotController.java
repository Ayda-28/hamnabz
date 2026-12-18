package com.example.demo.schedule.controller;

import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.schedule.dto.LeaveResponse;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.schedule.service.TimeSlotService;
import com.example.demo.shared.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/slots")
// TimeSlotController: درخواست‌های ورودی این قابلیت را دریافت و به لایهٔ سرویس هدایت می‌کند.
public class TimeSlotController {

    // احراز هویت و اعتبارسنجی ورودی پیش از اجرای عملیات اصلی انجام می‌شود.
    private final TimeSlotService timeSlotService;
    // پاسخ این مسیر باید با قرارداد API هماهنگ بماند تا مصرف‌کنندگان دچار ناسازگاری نشوند.
    private final CurrentUserProvider currentUserProvider;

    public TimeSlotController(TimeSlotService timeSlotService,
                              CurrentUserProvider currentUserProvider) {
        this.timeSlotService = timeSlotService;
        this.currentUserProvider = currentUserProvider;
    }

    @Operation(summary = "ساخت زمان‌های آزاد")
    @PostMapping("/generate")
    public ResponseEntity<?> generateSlots(@Valid @RequestBody TimeSlotGenerateRequest request) {
        Long doctorId = currentUserProvider.currentStaffDoctorId();
        Long actorId = currentUserProvider.currentUserId();
        List<TimeSlot> slots = timeSlotService.generateSlots(doctorId, actorId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "زمان‌ها با موفقیت ثبت شدند",
                "count", slots.size()
        ));
    }

    @Operation(summary = "ثبت مرخصی پزشک")
    @PostMapping("/leave")
    public ResponseEntity<?> addLeave(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long doctorId = currentUserProvider.currentStaffDoctorId();
        Long actorId = currentUserProvider.currentUserId();
        long bookedCount = timeSlotService.countBookedAppointmentsInRange(doctorId, startDate, endDate);
        timeSlotService.addLeave(doctorId, actorId, startDate, endDate);
        return ResponseEntity.ok(Map.of(
                "message", "مرخصی ثبت شد و زمان‌ها مسدود شدند",
                "bookedAppointmentsInRange", bookedCount
        ));
    }

    @GetMapping("/leaves")
    public ResponseEntity<?> getMyLeaves() {
        Long doctorId = currentUserProvider.currentStaffDoctorId();
        List<LeaveResponse> leaves = timeSlotService.getLeavesForDoctor(doctorId);
        return ResponseEntity.ok(leaves);
    }

    @GetMapping("/doctor/{doctorId}/available")
    public ResponseEntity<?> getAvailableSlots(@PathVariable Long doctorId) {
        List<TimeSlot> slots = timeSlotService.getUpcomingAvailableSlots(doctorId);
        List<com.example.demo.schedule.dto.AvailableSlotResponse> response = slots.stream()
                .map(slot -> new com.example.demo.schedule.dto.AvailableSlotResponse(
                        slot.getId(), slot.getStartAt(), slot.getEndAt()))
                .toList();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSlot(@PathVariable Long id) {
        Long doctorId = currentUserProvider.currentStaffDoctorId();
        Long actorId = currentUserProvider.currentUserId();
        timeSlotService.deleteSlot(id, doctorId, actorId);
        return ResponseEntity.ok(Map.of("message", "زمان با موفقیت حذف شد"));
    }

    @DeleteMapping
    public ResponseEntity<?> deleteSlotsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long doctorId = currentUserProvider.currentStaffDoctorId();
        Long actorId = currentUserProvider.currentUserId();
        timeSlotService.deleteSlotsByDate(doctorId, actorId, date);
        return ResponseEntity.ok(Map.of("message", "زمان‌های آزاد آن روز حذف شدند"));
    }
}
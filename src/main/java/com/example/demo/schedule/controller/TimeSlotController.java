package com.example.demo.schedule.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.Secretary;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.SecretaryRepository;
import com.example.demo.schedule.dto.LeaveResponse;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.schedule.service.TimeSlotService;
import com.example.demo.security.CurrentUserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/slots")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;
    private final DoctorRepository doctorRepository;
    private final SecretaryRepository secretaryRepository;
    private final CurrentUserService currentUserService;

    public TimeSlotController(TimeSlotService timeSlotService,
            DoctorRepository doctorRepository,
            SecretaryRepository secretaryRepository,
            CurrentUserService currentUserService) {
        this.timeSlotService = timeSlotService;
        this.doctorRepository = doctorRepository;
        this.secretaryRepository = secretaryRepository;
        this.currentUserService = currentUserService;
    }

    private Long extractDoctorId() {
        User user = currentUserService.getCurrentUser();
        Long userId = user.getId();

        Doctor doctor = doctorRepository.findByUserId(userId).orElse(null);
        if (doctor != null) {
            requireApproved(doctor);
            return doctor.getId();
        }

        Secretary sec = secretaryRepository.findByUserId(userId).orElse(null);
        if (sec != null && sec.getDoctor() != null) {
            Doctor secDoctor = doctorRepository.findById(sec.getDoctor().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "پزشک مرتبط یافت نشد"));
            requireApproved(secDoctor);
            return secDoctor.getId();
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "شما به پنل پزشک دسترسی ندارید");
    }

    private void requireApproved(Doctor d) {
        if (d.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "حساب پزشک هنوز تأیید نشده است");
        }
    }

    @Operation(summary = "ساخت زمان‌های آزاد", description = "زمان‌های آزاد را در بازه و مدت مشخص‌شده برای پزشک (یا منشی به نمایندگی از او) می‌سازد.")
    @PostMapping("/generate")
    public ResponseEntity<?> generateSlots(@RequestBody TimeSlotGenerateRequest request) {
        Long doctorId = extractDoctorId();
        User actor = currentUserService.getCurrentUser();
        List<TimeSlot> slots = timeSlotService.generateSlots(doctorId, actor.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "زمان‌ها با موفقیت ثبت شدند",
                "count", slots.size()
        ));
    }

    @Operation(summary = "ثبت مرخصی پزشک", description = "بازه‌ی مرخصی پزشک را ثبت می‌کند. زمان آزاد در این بازه نمایش داده نمی‌شود و نوبت‌های رزروشده حذف نمی‌شوند.")
    @PostMapping("/leave")
    public ResponseEntity<?> addLeave(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long doctorId = extractDoctorId();
        User actor = currentUserService.getCurrentUser();
        long bookedCount = timeSlotService.countBookedAppointmentsInRange(doctorId, startDate, endDate);
        timeSlotService.addLeave(doctorId, actor.getId(), startDate, endDate);
        return ResponseEntity.ok(Map.of(
                "message", "مرخصی ثبت شد و زمان‌ها مسدود شدند",
                "bookedAppointmentsInRange", bookedCount
        ));
    }

    @GetMapping("/leaves")
    public ResponseEntity<?> getMyLeaves() {
        Long doctorId = extractDoctorId();
        List<LeaveResponse> leaves = timeSlotService.getLeavesForDoctor(doctorId);
        return ResponseEntity.ok(leaves);
    }

    @Operation(summary = "زمان‌های آزاد پزشک (احراز هویت‌شده)", description = "زمان‌های آزاد پزشک را برای کاربران واردشده برمی‌گرداند.")
    @GetMapping("/doctor/{doctorId}/available")
    public ResponseEntity<?> getAvailableSlots(@PathVariable Long doctorId) {
        List<TimeSlot> slots = timeSlotService.getAvailableSlotsForDoctor(doctorId);

        // تبدیل به DTO
        List<com.example.demo.schedule.dto.AvailableSlotResponse> response = slots.stream()
                .map(slot -> new com.example.demo.schedule.dto.AvailableSlotResponse(
                        slot.getId(), slot.getStartAt(), slot.getEndAt()))
                .toList();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSlot(@PathVariable Long id) {
        Long doctorId = extractDoctorId();
        User actor = currentUserService.getCurrentUser();
        timeSlotService.deleteSlot(id, doctorId, actor.getId());
        return ResponseEntity.ok(Map.of("message", "زمان با موفقیت حذف شد"));
    }

    @DeleteMapping
    public ResponseEntity<?> deleteSlotsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long doctorId = extractDoctorId();
        User actor = currentUserService.getCurrentUser();
        timeSlotService.deleteSlotsByDate(doctorId, actor.getId(), date);
        return ResponseEntity.ok(Map.of("message", "زمان‌های آزاد آن روز حذف شدند"));
    }
}

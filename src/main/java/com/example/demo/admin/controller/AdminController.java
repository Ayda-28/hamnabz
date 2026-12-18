package com.example.demo.admin.controller;

import com.example.demo.admin.dto.AdminDoctorView;
import com.example.demo.admin.dto.AdminReviewRequest;
import com.example.demo.admin.dto.DeactivateDoctorRequest;
import com.example.demo.admin.service.AdminService;
import com.example.demo.shared.security.CurrentUserProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final CurrentUserProvider currentUserProvider;

    public AdminController(AdminService adminService, CurrentUserProvider currentUserProvider) {
        this.adminService = adminService;
        this.currentUserProvider = currentUserProvider;
    }

    @Operation(summary = "فهرست درخواست‌های در انتظار")
    @GetMapping("/doctors/pending")
    public ResponseEntity<List<AdminDoctorView>> getPendingDoctors() {
        return ResponseEntity.ok(adminService.getPendingDoctors());
    }

    @Operation(summary = "تأیید یا رد درخواست پزشک")
    @PostMapping("/doctors/{doctorId}/review")
    public ResponseEntity<?> reviewDoctor(@PathVariable Long doctorId,
                                          @Valid @RequestBody AdminReviewRequest request) {
        Long adminId = currentUserProvider.currentUserId();
        String result = adminService.reviewDoctor(doctorId, request, adminId);
        return ResponseEntity.ok(Map.of("message", result));
    }

    // --- APIهای جدید برای پنل ادمین ---
    @GetMapping("/doctors")
    public ResponseEntity<List<AdminDoctorView>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    // endpoint غیرفعال‌سازی پزشک (B1-7: اعتبارسنجی دلیل با DTO)
    @Operation(summary = "غیرفعال‌سازی پزشک")
    @PostMapping("/doctors/{doctorId}/deactivate")
    public ResponseEntity<?> deactivateDoctor(@PathVariable Long doctorId,
                                              @Valid @RequestBody DeactivateDoctorRequest request) {
        Long adminId = currentUserProvider.currentUserId();
        String result = adminService.deactivateDoctor(doctorId, request.reason, adminId);
        long upcoming = adminService.countUpcomingReservedAppointments(doctorId);
        return ResponseEntity.ok(Map.of("message", result, "upcomingAppointmentsCount", upcoming));
    }

    // endpoint فعال‌سازی مجدد پزشک
    @Operation(summary = "فعال‌سازی مجدد پزشک")
    @PostMapping("/doctors/{doctorId}/activate")
    public ResponseEntity<?> activateDoctor(@PathVariable Long doctorId) {
        Long adminId = currentUserProvider.currentUserId();
        String result = adminService.activateDoctor(doctorId, adminId);
        return ResponseEntity.ok(Map.of("message", result));
    }
}
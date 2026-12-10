/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.user.dto.AdminReviewRequest;
import com.example.demo.entity.Doctor;
import com.example.demo.user.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @Operation(summary = "فهرست درخواست‌های در انتظار", description = "درخواست‌های عضویت پزشکانی را برمی‌گرداند که هنوز بررسی نشده‌اند. فقط برای مدیر.")
    @GetMapping("/doctors/pending")
    public ResponseEntity<List<Doctor>> getPendingDoctors() {
        return ResponseEntity.ok(adminService.getPendingDoctors());
    }

    @Operation(summary = "تأیید یا رد درخواست پزشک", description = "درخواست عضویت پزشک را تأیید یا رد می‌کند. مدیر انجام‌دهنده و زمان تصمیم ثبت می‌شود.")
    @PostMapping("/doctors/{doctorId}/review")
    public ResponseEntity<?> reviewDoctor(
            @PathVariable Long doctorId,
            @RequestBody AdminReviewRequest request,
            Authentication authentication) {
        
        Long adminId = Long.parseLong(authentication.getName());
        String result = adminService.reviewDoctor(doctorId, request, adminId);
        return ResponseEntity.ok(Map.of("message", result));
    }

    // --- APIهای جدید برای پنل ادمین ---
    @Operation(summary = "فهرست همه‌ی پزشکان", description = "وضعیت حساب همه‌ی پزشکان (در انتظار، تأییدشده، ردشده، غیرفعال) را برمی‌گرداند.")
    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @Operation(summary = "تغییر وضعیت فعال‌بودن پزشک", description = "وضعیت حساب پزشک را تغییر می‌دهد. فقط برای مدیر.")
    @PutMapping("/doctors/{doctorId}/toggle-status")
    public ResponseEntity<?> toggleDoctorStatus(@PathVariable Long doctorId, Authentication authentication) {
        Long adminId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(Map.of("message", adminService.toggleDoctorStatus(doctorId, adminId)));
    }
}
package com.example.demo.user.controller;

import com.example.demo.user.dto.AdminDoctorView;
import com.example.demo.user.dto.AdminReviewRequest;
import com.example.demo.user.service.AdminService;
import com.example.demo.security.CurrentUserProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final CurrentUserProvider currentUserProvider;

    public AdminController(AdminService adminService, CurrentUserProvider currentUserProvider) {
        this.adminService = adminService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/doctors/pending")
    public ResponseEntity<List<AdminDoctorView>> getPendingDoctors() {
        return ResponseEntity.ok(adminService.getPendingDoctors());
    }

    @PostMapping("/doctors/{doctorId}/review")
    public ResponseEntity<?> reviewDoctor(@PathVariable Long doctorId, @RequestBody AdminReviewRequest request) {
        Long adminId = currentUserProvider.currentUserId();
        String result = adminService.reviewDoctor(doctorId, request, adminId);
        return ResponseEntity.ok(Map.of("message", result));
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<AdminDoctorView>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @PutMapping("/doctors/{doctorId}/toggle-status")
    public ResponseEntity<?> toggleDoctorStatus(@PathVariable Long doctorId) {
        Long adminId = currentUserProvider.currentUserId();
        return ResponseEntity.ok(Map.of("message", adminService.toggleDoctorStatus(doctorId, adminId)));
    }
}
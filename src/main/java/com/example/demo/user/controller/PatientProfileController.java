package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserService;
import com.example.demo.user.dto.PatientProfileRequest;
import com.example.demo.user.dto.PatientProfileResponse;
import com.example.demo.user.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/patients/me")
public class PatientProfileController {

    private final PatientService patientService;
    private final CurrentUserService currentUserService;

    public PatientProfileController(PatientService patientService, CurrentUserService currentUserService) {
        this.patientService = patientService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "مشاهده‌ی پروفایل بیمار", description = "اطلاعات حساب بیمار جاری را برمی‌گرداند.")
    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        Long userId = currentUserService.getCurrentUserId();
        return ResponseEntity.ok(patientService.getProfile(userId));
    }

    @Operation(summary = "ویرایش پروفایل بیمار", description = "اطلاعات پایه‌ی حساب بیمار جاری را به‌روز می‌کند.")
    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody PatientProfileRequest request) {
        Long userId = currentUserService.getCurrentUserId();
        return ResponseEntity.ok(patientService.updateProfile(userId, request));
    }
}
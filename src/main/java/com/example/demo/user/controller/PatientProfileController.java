package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.PatientProfileRequest;
import com.example.demo.user.dto.PatientProfileResponse;
import com.example.demo.user.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patient/profile")
public class PatientProfileController {

    private final PatientService patientService;
    private final CurrentUserProvider currentUserProvider;

    public PatientProfileController(PatientService patientService, CurrentUserProvider currentUserProvider) {
        this.patientService = patientService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        Long userId = currentUserProvider.currentUserId(); // فقط برای گرفتن userId
        return ResponseEntity.ok(patientService.getProfile(userId));
    }

    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody PatientProfileRequest request) {
        Long userId = currentUserProvider.currentUserId(); // فقط برای گرفتن userId
        return ResponseEntity.ok(patientService.updateProfile(userId, request));
    }
}
package com.example.demo.user.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor/profile")
public class DoctorProfileController {

    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final CurrentUserProvider currentUserProvider;

    public DoctorProfileController(DoctorRepository doctorRepository, DoctorService doctorService, CurrentUserProvider currentUserProvider) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        Long doctorId = currentUserProvider.currentDoctorId(); // شناسه‌ی ردیف doctors
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));
        return ResponseEntity.ok(doctor);
    }

    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody DoctorProfileUpdateRequest request) {
        Long userId = currentUserProvider.currentUserId(); // شناسه‌ی کاربر
        Doctor updatedDoctor = doctorService.updateProfile(userId, request);
        return ResponseEntity.ok(updatedDoctor);
    }
}
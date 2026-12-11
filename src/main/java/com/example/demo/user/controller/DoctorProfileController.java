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

    public DoctorProfileController(DoctorRepository doctorRepository,
                                   DoctorService doctorService,
                                   CurrentUserProvider currentUserProvider) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        Long userId = currentUserProvider.currentUserId();
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));
        return ResponseEntity.ok(doctor);
    }

    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody DoctorProfileUpdateRequest request) {
        // Enforces FR-07: currentDoctorId() throws 403 if the doctor is not APPROVED.
        currentUserProvider.currentDoctorId();

        Long userId = currentUserProvider.currentUserId();
        Doctor updatedDoctor = doctorService.updateProfile(userId, request);
        return ResponseEntity.ok(updatedDoctor);
    }
}
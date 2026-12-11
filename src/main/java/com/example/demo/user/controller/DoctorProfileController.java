package com.example.demo.user.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.security.CurrentUserProvider;
import com.example.demo.security.CurrentUserService;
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
    private final CurrentUserService currentUserService;
    private final CurrentUserProvider currentUserProvider;

    public DoctorProfileController(DoctorRepository doctorRepository,
                                   DoctorService doctorService,
                                   CurrentUserService currentUserService,
                                   CurrentUserProvider currentUserProvider) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
        this.currentUserService = currentUserService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        User user = currentUserService.getCurrentUser();
        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));
        return ResponseEntity.ok(doctor);
    }

    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody DoctorProfileUpdateRequest request) {
        // Throws 403 if the doctor is not APPROVED. The returned value is not needed here.
        currentUserProvider.currentDoctorId();

        Long userId = currentUserService.getCurrentUser().getId();
        Doctor updatedDoctor = doctorService.updateProfile(userId, request);
        return ResponseEntity.ok(updatedDoctor);
    }
}
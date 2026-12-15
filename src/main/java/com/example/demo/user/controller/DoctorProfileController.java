package com.example.demo.user.controller;

import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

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
        // GET برای همه باز است (حتی PENDING و REJECTED)
        Long userId = currentUserProvider.currentUserId();
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));
        return ResponseEntity.ok(doctor);
    }

    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody DoctorProfileUpdateRequest request) {
        // PUT فقط برای APPROVED
        Long userId = currentUserProvider.currentDoctorId(); // اگر APPROVED نباشد، ۴۰۳ می‌دهد
        // نکته: currentDoctorId() آیدی ردیف doctors را می‌دهد، اما DoctorService با userId کار می‌کند
        // پس از currentUserId() برای فراخوانی سرویس استفاده می‌کنیم
        Long currentUserId = currentUserProvider.currentUserId();
        Doctor updatedDoctor = doctorService.updateProfile(currentUserId, request);
        return ResponseEntity.ok(updatedDoctor);
    }
}
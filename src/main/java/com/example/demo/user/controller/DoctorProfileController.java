package com.example.demo.user.controller;

import com.example.demo.common.BusinessException;
import com.example.demo.entity.Doctor;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor/profile")
public class DoctorProfileController {

    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final CurrentUserProvider currentUserProvider;

    public DoctorProfileController(DoctorRepository doctorRepository, DoctorService doctorService, CurrentUserService currentUserService) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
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
        // PUT فقط برای APPROVED؛ currentDoctorId() خودش ۴۰۳ می‌دهد
        Long userId = currentUserProvider.currentDoctorId();
        // currentDoctorId() آیدی ردیف doctors را می‌دهد، اما DoctorService با userId کار می‌کند
        // پس باید userId را از doctor بگیریم یا سرویس را تغییر دهیم
        // راه ساده‌تر: از currentUserId() استفاده کنیم و خودمان چک کنیم
        Long currentUserId = currentUserProvider.currentUserId();
        // چک می‌کنیم که پزشک APPROVED باشد (همان کاری که currentDoctorId انجام می‌دهد)
        Long doctorId = currentUserProvider.currentDoctorId(); // اگر APPROVED نباشد، ۴۰۳ می‌دهد
        Doctor updatedDoctor = doctorService.updateProfile(currentUserId, request);
        return ResponseEntity.ok(updatedDoctor);
    }
}
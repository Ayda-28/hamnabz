package com.example.demo.user.controller;

import com.example.demo.common.BusinessException;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.security.CurrentUserService;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/doctors/me")
public class DoctorProfileController {

    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final CurrentUserService currentUserService;

    public DoctorProfileController(DoctorRepository doctorRepository, DoctorService doctorService, CurrentUserService currentUserService) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "مشاهده‌ی پروفایل پزشک", description = "اطلاعات حرفه‌ای حساب پزشک جاری را برمی‌گرداند.")
    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        User user = currentUserService.getCurrentUser();
        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BusinessException("پزشک یافت نشد"));
        return ResponseEntity.ok(doctor);
    }

    @Operation(summary = "ویرایش پروفایل پزشک", description = "اطلاعات حرفه‌ای قابل تغییر پزشک جاری را به‌روز می‌کند.")
    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody DoctorProfileUpdateRequest request) {
        User user = currentUserService.getCurrentUser();
        Doctor updatedDoctor = doctorService.updateProfile(user.getId(), request);
        return ResponseEntity.ok(updatedDoctor);
    }
}
package com.example.demo.user.controller;

import com.example.demo.config.BusinessException;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.security.CurrentUserService;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors/me")
public class DoctorProfileController {

    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final CurrentUserService currentUserService;

    public DoctorProfileController(DoctorRepository doctorRepository,
                                   DoctorService doctorService,
                                   CurrentUserService currentUserService) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        User user = currentUserService.getCurrentUser();
        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));
        return ResponseEntity.ok(doctor);
    }

    @PutMapping
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody DoctorProfileUpdateRequest request) {
        User user = currentUserService.getCurrentUser();
        Doctor updatedDoctor = doctorService.updateProfile(user.getId(), request);
        return ResponseEntity.ok(updatedDoctor);
    }
}
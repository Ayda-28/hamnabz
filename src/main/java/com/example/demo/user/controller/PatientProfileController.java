package com.example.demo.user.controller;

import com.example.demo.user.dto.PatientProfileRequest;
import com.example.demo.user.dto.PatientProfileResponse;
import com.example.demo.user.entity.Patient;
import com.example.demo.user.entity.User;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.security.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patient/profile") // مسیر استاندارد
public class PatientProfileController {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public PatientProfileController(PatientRepository patientRepository,
                                    UserRepository userRepository,
                                    CurrentUserService currentUserService) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile() {
        User user = currentUserService.getCurrentUser();
        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("بیمار یافت نشد"));

        PatientProfileResponse response = new PatientProfileResponse(
                patient.getId(),
                user.getFirstName(),
                user.getLastName(),
                patient.getNationalCode(),
                user.getPhone()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping
    @Transactional
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody PatientProfileRequest request) {
        User user = currentUserService.getCurrentUser();
        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("بیمار یافت نشد"));

        // بررسی تکراری نبودن کد ملی
        if (!patient.getNationalCode().equals(request.getNationalCode())) {
            if (patientRepository.existsByNationalCode(request.getNationalCode())) {
                throw new RuntimeException("کد ملی وارد شده متعلق به بیمار دیگری است");
            }
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        patient.setNationalCode(request.getNationalCode());

        userRepository.save(user);
        patientRepository.save(patient);

        PatientProfileResponse response = new PatientProfileResponse(
                patient.getId(),
                user.getFirstName(),
                user.getLastName(),
                patient.getNationalCode(),
                user.getPhone()
        );
        return ResponseEntity.ok(response);
    }
}
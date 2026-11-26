/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.user.entity.Patient;
import com.example.demo.user.repository.PatientRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients/me")
public class PatientProfileController {

    private final PatientRepository patientRepository;

    public PatientProfileController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile(Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("بیمار یافت نشد"));
        return ResponseEntity.ok(patient);
    }
}
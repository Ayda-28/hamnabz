/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.repository.DoctorRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors/me")
public class DoctorProfileController {

    private final DoctorRepository doctorRepository;

    public DoctorProfileController(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @GetMapping
    public ResponseEntity<?> getMyProfile(Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));
        return ResponseEntity.ok(doctor);
    }
}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.user.dto.DoctorRegisterRequest;
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.service.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody DoctorRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", doctorService.registerDoctor(request)));
    }

    @GetMapping("/approved")
    public ResponseEntity<List<Doctor>> getApprovedDoctors() {
        return ResponseEntity.ok(doctorService.getApprovedDoctors());
    }
}
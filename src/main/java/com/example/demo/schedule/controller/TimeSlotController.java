/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.schedule.entity.TimeSlot;
import com.example.demo.schedule.service.TimeSlotService;
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.entity.Secretary;
import com.example.demo.user.enums.ApprovalStatus;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.SecretaryRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/slots")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;
    private final DoctorRepository doctorRepository;
    private final SecretaryRepository secretaryRepository;

    public TimeSlotController(TimeSlotService timeSlotService, 
                              DoctorRepository doctorRepository,
                              SecretaryRepository secretaryRepository) {
        this.timeSlotService = timeSlotService;
        this.doctorRepository = doctorRepository;
        this.secretaryRepository = secretaryRepository;
    }

    private Long extractDoctorId(Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        Doctor doctor = doctorRepository.findByUserId(userId).orElse(null);
        if (doctor != null) {
            requireApproved(doctor);
            return doctor.getId();
        }
        Secretary sec = secretaryRepository.findByUserId(userId).orElse(null);
        if (sec != null) {
            requireApproved(sec.getDoctor());
            return sec.getDoctor().getId();
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "شما به پنل پزشک دسترسی ندارید");
    }

    private void requireApproved(Doctor d) {
        if (d.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "حساب پزشک هنوز تأیید نشده است");
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateSlots(@RequestBody TimeSlotGenerateRequest request, Authentication auth) {
        Long doctorId = extractDoctorId(auth);
        List<TimeSlot> slots = timeSlotService.generateSlots(doctorId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "زمان‌ها با موفقیت ثبت شدند",
                "count", slots.size()
        ));
    }

    @PostMapping("/leave")
    public ResponseEntity<?> addLeave(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication auth) {
        Long doctorId = extractDoctorId(auth);
        timeSlotService.addLeave(doctorId, startDate, endDate);
        return ResponseEntity.ok(Map.of("message", "مرخصی ثبت شد و زمان‌ها مسدود شدند"));
    }
}
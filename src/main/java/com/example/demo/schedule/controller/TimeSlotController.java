package com.example.demo.schedule.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.Secretary;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.SecretaryRepository;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.schedule.service.TimeSlotService;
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
            Doctor secDoctor = doctorRepository.findById(sec.getDoctor().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "پزشک مرتبط یافت نشد"));
            requireApproved(secDoctor);
            return secDoctor.getId();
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
        Long actorUserId = Long.parseLong(auth.getName());
        timeSlotService.addLeave(doctorId, actorUserId, startDate, endDate);
        return ResponseEntity.ok(Map.of("message", "مرخصی ثبت شد و زمان‌ها مسدود شدند"));
    }
}
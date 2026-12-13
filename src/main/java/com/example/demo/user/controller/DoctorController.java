package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.DoctorPublicView;
import com.example.demo.user.dto.SecretaryCreateRequest;
import com.example.demo.user.dto.SecretaryView;
import com.example.demo.user.service.DoctorService;
import com.example.demo.user.service.SecretaryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DoctorController {

    private final DoctorService doctorService;
    private final SecretaryService secretaryService;
    private final CurrentUserProvider currentUserProvider;

    public DoctorController(DoctorService doctorService, SecretaryService secretaryService, CurrentUserProvider currentUserProvider) {
        this.doctorService = doctorService;
        this.secretaryService = secretaryService;
        this.currentUserProvider = currentUserProvider;
    }

    // --- جست‌وجوی عمومی پزشکان (B3-6 و B2-8) ---
    @GetMapping("/public/doctors")
    public ResponseEntity<List<DoctorPublicView>> getApprovedDoctors(
            @RequestParam(required = false, defaultValue = "") String query,
            @RequestParam(required = false, defaultValue = "") String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("user.lastName").ascending());
        Page<DoctorPublicView> result = doctorService.searchApproved(query, city, pageable)
                .map(DoctorPublicView::from);

        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }

    // --- مدیریت منشی‌ها توسط پزشک (B3-1) ---

    @PostMapping("/doctors/me/secretaries")
    public ResponseEntity<?> createSecretary(@Valid @RequestBody SecretaryCreateRequest request) {
        Long doctorUserId = currentUserProvider.currentUserId();
        Long actorUserId = currentUserProvider.currentUserId();
        SecretaryView view = secretaryService.createSecretary(doctorUserId, actorUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(view);
    }

    @GetMapping("/doctors/me/secretaries")
    public ResponseEntity<?> getMySecretaries() {
        Long doctorId = currentUserProvider.currentDoctorId();
        List<SecretaryView> list = secretaryService.getSecretariesForDoctor(doctorId);
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/doctors/me/secretaries/{id}")
    public ResponseEntity<?> unlinkSecretary(@PathVariable Long id) {
        Long doctorId = currentUserProvider.currentDoctorId();
        Long actorUserId = currentUserProvider.currentUserId();
        secretaryService.unlinkSecretary(id, doctorId, actorUserId);
        return ResponseEntity.ok(Map.of("message", "منشی با موفقیت حذف شد"));
    }
}
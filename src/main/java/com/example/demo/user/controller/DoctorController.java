package com.example.demo.user.controller;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.user.dto.SecretaryCreateRequest;
import com.example.demo.user.dto.SecretaryView;
import com.example.demo.user.service.SecretaryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DoctorController {

    private final SecretaryService secretaryService;
    private final CurrentUserProvider currentUserProvider;

    public DoctorController(SecretaryService secretaryService, CurrentUserProvider currentUserProvider) {
        this.secretaryService = secretaryService;
        this.currentUserProvider = currentUserProvider;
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

    @PostMapping("/doctors/me/secretaries/{id}/deactivate")
    public ResponseEntity<?> deactivateSecretary(@PathVariable Long id) {
        return changeSecretaryStatus(id, false);
    }

    @PostMapping("/doctors/me/secretaries/{id}/activate")
    public ResponseEntity<?> activateSecretary(@PathVariable Long id) {
        return changeSecretaryStatus(id, true);
    }

    private ResponseEntity<?> changeSecretaryStatus(Long id, boolean active) {
        Long doctorId = currentUserProvider.currentDoctorId();
        Long actorUserId = currentUserProvider.currentUserId();
        secretaryService.setSecretaryActive(id, doctorId, actorUserId, active);
        return ResponseEntity.ok(Map.of("message", active ? "منشی فعال شد" : "منشی غیرفعال شد"));
    }
}
package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.AccessDoctorView;
import com.example.demo.user.service.AccessDoctorService;
import com.example.demo.user.service.AccessRevocationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** بیمار فهرست پزشکان مرتبط را می‌بیند و دسترسی هر پزشک را لغو یا بازگردانی می‌کند. */
@RestController
@RequestMapping("/api/patients/me")
public class PatientAccessController {

    private final AccessRevocationService revocationService;
    private final AccessDoctorService accessDoctorService;
    private final CurrentUserProvider currentUser;

    public PatientAccessController(AccessRevocationService revocationService,
                                   AccessDoctorService accessDoctorService,
                                   CurrentUserProvider currentUser) {
        this.revocationService = revocationService;
        this.accessDoctorService = accessDoctorService;
        this.currentUser = currentUser;
    }

    @GetMapping("/access-doctors")
    public List<AccessDoctorView> accessDoctors() {
        return accessDoctorService.list(currentUser.currentPatientId());
    }

    @PostMapping("/access-revocations/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable Long doctorId) {
        revocationService.revoke(currentUser.currentPatientId(), doctorId);
    }

    @DeleteMapping("/access-revocations/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restore(@PathVariable Long doctorId) {
        revocationService.restore(currentUser.currentPatientId(), doctorId);
    }
}

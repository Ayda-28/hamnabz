package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.AccessDoctorView;
import com.example.demo.user.dto.PatientProfileResponse;
import com.example.demo.user.service.AccessDoctorService;
import com.example.demo.user.service.AccessRevocationService;
import com.example.demo.user.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

/** بیمار پروفایل خود را می‌بیند، فهرست پزشکان مرتبط را می‌بیند و دسترسی هر پزشک را لغو یا بازگردانی می‌کند. */
@RestController
@RequestMapping("/api/patients/me")
public class PatientAccessController {

    private final AccessRevocationService revocationService;
    private final AccessDoctorService accessDoctorService;
    private final CurrentUserProvider currentUser;
    private final PatientService patientService;

    public PatientAccessController(AccessRevocationService revocationService,
                                   AccessDoctorService accessDoctorService,
                                   CurrentUserProvider currentUser,
                                   PatientService patientService) {
        this.revocationService = revocationService;
        this.accessDoctorService = accessDoctorService;
        this.currentUser = currentUser;
        this.patientService = patientService;
    }

    @Operation(summary = "مشاهده‌ی پروفایل بیمار جاری", description = "اطلاعات حساب بیمار جاری را برمی‌گرداند.")
    @GetMapping
    public PatientProfileResponse me() {
        return patientService.getProfile(currentUser.currentUserId());
    }

    @Operation(summary = "فهرست پزشکان مرتبط", description = "پزشکان مرتبط با بیمار جاری و وضعیت دسترسی هر یک را برمی‌گرداند.")
    @GetMapping("/access-doctors")
    public List<AccessDoctorView> accessDoctors() {
        return accessDoctorService.list(currentUser.currentPatientId());
    }

    @Operation(summary = "لغو دسترسی پزشک به پرونده", description = "دسترسی پزشک مشخص‌شده به اطلاعات پزشکی بیمار جاری را لغو می‌کند.")
    @PostMapping("/access-revocations/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable Long doctorId) {
        revocationService.revoke(currentUser.currentPatientId(), doctorId);
    }

    @Operation(summary = "بازگردانی دسترسی پزشک", description = "لغو دسترسی قبلی پزشک را برمی‌دارد و دسترسی او را دوباره فعال می‌کند.")
    @DeleteMapping("/access-revocations/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restore(@PathVariable Long doctorId) {
        revocationService.restore(currentUser.currentPatientId(), doctorId);
    }
}
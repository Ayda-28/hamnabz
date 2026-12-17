package com.example.demo.access.controller;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.user.dto.AccessDoctorView;
import com.example.demo.user.dto.PatientProfileRequest;
import com.example.demo.user.dto.PatientProfileResponse;
import com.example.demo.access.service.AccessDoctorService;
import com.example.demo.access.service.AccessRevocationService;
import com.example.demo.user.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "ویرایش پروفایل بیمار جاری", description = "نام، نام خانوادگی، کد ملی و موبایل بیمار جاری را به‌روز می‌کند.")
    @PutMapping
    public PatientProfileResponse updateMe(@Valid @RequestBody PatientProfileRequest request) {
        return patientService.updateProfile(currentUser.currentUserId(), request);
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

    /**
     * B1-11: حذف نرم حساب بیمار. بدنه‌ی درخواست باید {password} باشد.
     * نکته: چون مسیر DELETE است، نیاز به احراز هویت و نقش PATIENT دارد (در SecurityConfiguration تامین شده).
     */
    public static class DeleteAccountRequest {
        public String password;
    }

    @Operation(summary = "حذف حساب بیمار", description = "حساب بیمار جاری را نرم‌حذف می‌کند؛ نوبت‌های آینده لغو و اسلات‌ها آزاد می‌شوند.")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMe(@RequestBody DeleteAccountRequest request) {
        patientService.deleteAccount(currentUser.currentUserId(), request.password);
    }
}
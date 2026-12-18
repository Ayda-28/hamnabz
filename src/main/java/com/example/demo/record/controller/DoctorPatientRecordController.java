package com.example.demo.record.controller;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.record.dto.MedicalInfoResponse;
import com.example.demo.record.dto.VisitRequest;
import com.example.demo.record.dto.VisitResponse;
import com.example.demo.record.dto.VisitView;
import com.example.demo.record.service.PatientRecordService;
import com.example.demo.record.service.VisitQueryService;
import com.example.demo.record.service.VisitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

/** پرونده‌ی بیمار از دید پزشک: اطلاعات پزشکی، ویزیت‌ها و ثبت ویزیت/نسخه. */
@RestController
@RequestMapping("/api/doctors/me")
public class DoctorPatientRecordController {

    private final PatientRecordService recordService;
    private final VisitService visitService;
    private final VisitQueryService visitQueryService;
    private final CurrentUserProvider currentUser;

    public DoctorPatientRecordController(PatientRecordService recordService,
                                         VisitService visitService,
                                         VisitQueryService visitQueryService,
                                         CurrentUserProvider currentUser) {
        this.recordService = recordService;
        this.visitService = visitService;
        this.visitQueryService = visitQueryService;
        this.currentUser = currentUser;
    }

    @Operation(summary = "مشاهده‌ی اطلاعات پزشکی بیمار مرتبط", description = "اطلاعات پزشکی پایه‌ی بیمار را فقط برای پزشک مرتبط برمی‌گرداند. هر مشاهده ثبت می‌شود.")
    @GetMapping("/patients/{patientId}/medical-info")
    public List<MedicalInfoResponse> medicalInfo(@PathVariable Long patientId) {
        return recordService.viewMedicalInfo(currentUser.currentUserId(), currentUser.currentDoctorId(), patientId);
    }

    /** ویزیت‌هایی که همین پزشک برای بیمار ثبت کرده. */
    @Operation(summary = "مشاهده‌ی ویزیت‌های بیمار", description = "سوابق ویزیت‌های بیمار را برای پزشک مرتبط برمی‌گرداند.")
    @GetMapping("/patients/{patientId}/visits")
    public List<VisitView> patientVisits(@PathVariable Long patientId) {
        return visitQueryService.forDoctor(currentUser.currentUserId(), currentUser.currentDoctorId(), patientId);
    }

    /** هر بار فراخوانی یک نسخه‌ی جدید ویزیت می‌سازد و نسخه‌های قبلی می‌مانند (اصلاحیه). */
    @Operation(summary = "ثبت ویزیت", description = "نتیجه‌ی ویزیت (وضعیت بیمار، اقدامات درمانی و نسخه‌ی متنی) را برای نوبت مشخص‌شده ثبت می‌کند.")
    @PostMapping("/appointments/{appointmentId}/visit")
    @ResponseStatus(HttpStatus.CREATED)
    public VisitResponse recordVisit(@PathVariable Long appointmentId, @Valid @RequestBody VisitRequest request) {
        return visitService.record(currentUser.currentUserId(), currentUser.currentDoctorId(), appointmentId, request);
    }
}

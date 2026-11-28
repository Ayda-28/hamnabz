package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.MedicalInfoResponse;
import com.example.demo.user.dto.VisitRequest;
import com.example.demo.user.dto.VisitResponse;
import com.example.demo.user.dto.VisitView;
import com.example.demo.user.service.PatientRecordService;
import com.example.demo.user.service.VisitQueryService;
import com.example.demo.user.service.VisitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/patients/{patientId}/medical-info")
    public List<MedicalInfoResponse> medicalInfo(@PathVariable Long patientId) {
        return recordService.viewMedicalInfo(currentUser.currentUserId(), currentUser.currentDoctorId(), patientId);
    }

    /** ویزیت‌هایی که همین پزشک برای بیمار ثبت کرده. */
    @GetMapping("/patients/{patientId}/visits")
    public List<VisitView> patientVisits(@PathVariable Long patientId) {
        return visitQueryService.forDoctor(currentUser.currentUserId(), currentUser.currentDoctorId(), patientId);
    }

    /** هر بار فراخوانی یک نسخه‌ی جدید ویزیت می‌سازد و نسخه‌های قبلی می‌مانند (اصلاحیه). */
    @PostMapping("/appointments/{appointmentId}/visit")
    @ResponseStatus(HttpStatus.CREATED)
    public VisitResponse recordVisit(@PathVariable Long appointmentId, @Valid @RequestBody VisitRequest request) {
        return visitService.record(currentUser.currentUserId(), currentUser.currentDoctorId(), appointmentId, request);
    }
}

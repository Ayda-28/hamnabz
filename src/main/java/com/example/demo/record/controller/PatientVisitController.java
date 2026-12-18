package com.example.demo.record.controller;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.record.dto.VisitView;
import com.example.demo.record.service.VisitQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

/** ویزیت‌های خود بیمار (پروفایل بیمار). */
@RestController
@RequestMapping("/api/patients/me/visits")
public class PatientVisitController {

    private final VisitQueryService service;
    private final CurrentUserProvider currentUser;

    public PatientVisitController(VisitQueryService service, CurrentUserProvider currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @Operation(summary = "سوابق ویزیت‌های من", description = "ویزیت‌ها و نسخه‌های ساده‌ی ثبت‌شده‌ی بیمار جاری را فقط‌خواندنی برمی‌گرداند.")
    @GetMapping
    public List<VisitView> myVisits() {
        return service.forPatient(currentUser.currentPatientId());
    }
}

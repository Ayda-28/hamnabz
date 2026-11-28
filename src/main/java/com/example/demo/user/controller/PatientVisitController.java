package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.VisitView;
import com.example.demo.user.service.VisitQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    @GetMapping
    public List<VisitView> myVisits() {
        return service.forPatient(currentUser.currentPatientId());
    }
}

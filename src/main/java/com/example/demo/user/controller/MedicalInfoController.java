package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.MedicalInfoRequest;
import com.example.demo.user.dto.MedicalInfoResponse;
import com.example.demo.user.service.MedicalInfoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** اطلاعات پزشکی خود بیمار: بیماری‌های قبلی، داروها، حساسیت‌ها. */
@RestController
@RequestMapping("/api/patients/me/medical-info")
public class MedicalInfoController {

    private final MedicalInfoService service;
    private final CurrentUserProvider currentUser;

    public MedicalInfoController(MedicalInfoService service, CurrentUserProvider currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<MedicalInfoResponse> list() {
        return service.list(currentUser.currentPatientId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalInfoResponse add(@Valid @RequestBody MedicalInfoRequest request) {
        return service.add(currentUser.currentPatientId(), request);
    }

    @PutMapping("/{id}")
    public MedicalInfoResponse update(@PathVariable Long id, @Valid @RequestBody MedicalInfoRequest request) {
        return service.update(currentUser.currentPatientId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(currentUser.currentPatientId(), id);
    }
}

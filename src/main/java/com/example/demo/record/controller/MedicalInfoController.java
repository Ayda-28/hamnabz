package com.example.demo.record.controller;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.record.dto.MedicalInfoRequest;
import com.example.demo.record.dto.MedicalInfoResponse;
import com.example.demo.record.service.MedicalInfoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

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

    @Operation(summary = "فهرست اطلاعات پزشکی", description = "بیماری‌های قبلی، داروها و حساسیت‌های ثبت‌شده‌ی بیمار جاری را برمی‌گرداند.")
    @GetMapping
    public List<MedicalInfoResponse> list() {
        return service.list(currentUser.currentPatientId());
    }

    @Operation(summary = "افزودن اطلاعات پزشکی", description = "یک مورد جدید (بیماری قبلی، دارو یا حساسیت) برای بیمار جاری ثبت می‌کند.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalInfoResponse add(@Valid @RequestBody MedicalInfoRequest request) {
        return service.add(currentUser.currentPatientId(), request);
    }

    @Operation(summary = "ویرایش اطلاعات پزشکی", description = "مورد مشخص‌شده‌ی اطلاعات پزشکی بیمار جاری را ویرایش می‌کند.")
    @PutMapping("/{id}")
    public MedicalInfoResponse update(@PathVariable Long id, @Valid @RequestBody MedicalInfoRequest request) {
        return service.update(currentUser.currentPatientId(), id, request);
    }

    @Operation(summary = "حذف اطلاعات پزشکی", description = "مورد مشخص‌شده‌ی اطلاعات پزشکی بیمار جاری را حذف می‌کند.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(currentUser.currentPatientId(), id);
    }
}

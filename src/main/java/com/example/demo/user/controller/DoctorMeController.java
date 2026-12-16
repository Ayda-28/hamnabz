package com.example.demo.user.controller;

import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

/** پزشک وضعیت و پروفایل حرفه‌ای خود را می‌بیند و ویرایش می‌کند. */
@RestController
@RequestMapping("/api/doctors/me")
public class DoctorMeController {

    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final CurrentUserProvider currentUserProvider;

    public DoctorMeController(DoctorRepository doctorRepository,
                              DoctorService doctorService,
                              CurrentUserProvider currentUserProvider) {
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
        this.currentUserProvider = currentUserProvider;
    }

    @Operation(summary = "مشاهده‌ی پروفایل و وضعیت درخواست پزشک جاری",
            description = "وضعیت تأیید، دلیل رد و اطلاعات حرفه‌ای پزشک جاری را برمی‌گرداند.")
    @GetMapping
    public Doctor me() {
        Long userId = currentUserProvider.currentUserId();
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));
    }

    @Operation(summary = "ویرایش پروفایل حرفه‌ای پزشک تأییدشده",
            description = "فقط برای پزشک تأییدشده. پزشک در انتظار یا ردشده ۴۰۳ می‌گیرد.")
    @PutMapping
    public Doctor updateMe(@Valid @RequestBody DoctorProfileUpdateRequest request) {
        // FR-07: currentDoctorId() برای پزشک تأییدنشده ۴۰۳ برمی‌گرداند.
        currentUserProvider.currentDoctorId();
        Long userId = currentUserProvider.currentUserId();
        return doctorService.updateProfile(userId, request);
    }
}
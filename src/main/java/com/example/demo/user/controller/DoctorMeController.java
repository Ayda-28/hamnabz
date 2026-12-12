package com.example.demo.user.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.security.CurrentUserProvider;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

/** پزشک وضعیت و اطلاعات حرفه‌ای حساب خود را می‌بیند؛ حتی اگر هنوز تأیید نشده یا رد شده باشد. */
@RestController
@RequestMapping("/api/doctors/me")
public class DoctorMeController {

    private final DoctorRepository doctorRepository;
    private final CurrentUserProvider currentUser;

    public DoctorMeController(DoctorRepository doctorRepository, CurrentUserProvider currentUser) {
        this.doctorRepository = doctorRepository;
        this.currentUser = currentUser;
    }

    @Operation(summary = "مشاهده‌ی پروفایل و وضعیت درخواست پزشک جاری",
            description = "وضعیت تأیید، دلیل رد و اطلاعات حرفه‌ای پزشک جاری را برمی‌گرداند.")
    @GetMapping
    public Doctor me() {
        Long userId = currentUser.currentUserId();
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));
    }
}
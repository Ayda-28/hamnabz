package com.example.demo.auth.controller;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.auth.service.AuthService;
import com.example.demo.user.dto.DoctorRegisterRequest;
import com.example.demo.auth.dto.LoginRequest;
import com.example.demo.auth.dto.LoginResponse;
import com.example.demo.user.dto.RegisterRequest;
import com.example.demo.user.service.DoctorService;
import com.example.demo.auth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/auth")
// AuthController: درخواست‌های ورودی این قابلیت را دریافت و به لایهٔ سرویس هدایت می‌کند.
public class AuthController {

    // احراز هویت و اعتبارسنجی ورودی پیش از اجرای عملیات اصلی انجام می‌شود.
    private final UserService userService;
    // پاسخ این مسیر باید با قرارداد API هماهنگ بماند تا مصرف‌کنندگان دچار ناسازگاری نشوند.
    private final DoctorService doctorService;
    private final CurrentUserProvider currentUserProvider;
    private final AuthService authService;

    public AuthController(UserService userService, DoctorService doctorService,
                          CurrentUserProvider currentUserProvider,
                          AuthService authService) {
        this.userService = userService;
        this.doctorService = doctorService;
        this.currentUserProvider = currentUserProvider;
        this.authService = authService;
    }

    @Operation(summary = "ثبت‌نام بیمار", description = "حساب بیمار جدید را ایجاد می‌کند.")
    @PostMapping("/register/patient")
    public ResponseEntity<?> registerPatient(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", userService.registerPatient(request)));
    }

    @Operation(summary = "درخواست عضویت پزشک", description = "درخواست عضویت پزشک را ثبت می‌کند.")
    @PostMapping("/register/doctor")
    public ResponseEntity<?> registerDoctor(@Valid @RequestBody DoctorRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", doctorService.registerDoctor(request)));
    }

    @Operation(summary = "ورود به سامانه", description = "با نام کاربری و رمز عبور وارد می‌شود و توکن JWT برمی‌گرداند.")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "وضعیت نشست کاربر", description = "اطلاعات کاربر جاری (نقش، نام کامل و شناسه پزشک) را برمی‌گرداند. برای احراز هویت مجدد فرانت‌اند استفاده می‌شود.")
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        return ResponseEntity.ok(authService.getCurrentUser(currentUserProvider.currentUserId()));
    }
}

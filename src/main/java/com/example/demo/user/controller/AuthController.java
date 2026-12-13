
package com.example.demo.user.controller;

import com.example.demo.user.dto.DoctorRegisterRequest;
import com.example.demo.user.dto.LoginRequest;
import com.example.demo.user.dto.LoginResponse;
import com.example.demo.user.dto.RegisterRequest;
import com.example.demo.user.service.DoctorService;
import com.example.demo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final DoctorService doctorService;

    public AuthController(UserService userService, DoctorService doctorService) {
        this.userService = userService;
        this.doctorService = doctorService;
    }

    @Operation(summary = "ثبت‌نام بیمار", description = "حساب بیمار جدید را با اطلاعات هویتی، تماس و رمز عبور ایجاد می‌کند. پذیرش رضایت‌نامه (consentAccepted=true) الزامی است و در غیر این صورت پاسخ ۴۰۰ برمی‌گردد.")
    @PostMapping("/register/patient")
    public ResponseEntity<?> registerPatient(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", userService.registerPatient(request)));
    }

    @Operation(summary = "درخواست عضویت پزشک", description = "درخواست عضویت پزشک را با شماره نظام پزشکی و تخصص ثبت می‌کند. تا تأیید مدیر، امکانات تخصصی فعال نمی‌شود.")
    @PostMapping("/register/doctor")
    public ResponseEntity<?> registerDoctor(@RequestBody DoctorRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", doctorService.registerDoctor(request)));
    }

    @Operation(summary = "ورود به سامانه", description = "با نام کاربری و رمز عبور وارد می‌شود و توکن JWT برمی‌گرداند. برای همه‌ی نقش‌ها استفاده می‌شود.")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }
}
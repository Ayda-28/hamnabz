package com.example.demo.user.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.Secretary;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.RoleName;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.SecretaryRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.CurrentUserProvider;
import com.example.demo.user.dto.AuthMeResponse;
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
    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final SecretaryRepository secretaryRepository;

    public AuthController(UserService userService, DoctorService doctorService,
                          CurrentUserProvider currentUserProvider,
                          UserRepository userRepository,
                          DoctorRepository doctorRepository,
                          SecretaryRepository secretaryRepository) {
        this.userService = userService;
        this.doctorService = doctorService;
        this.currentUserProvider = currentUserProvider;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.secretaryRepository = secretaryRepository;
    }

    @Operation(summary = "ثبت‌نام بیمار", description = "حساب بیمار جدید را ایجاد می‌کند.")
    @PostMapping("/register/patient")
    public ResponseEntity<?> registerPatient(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", userService.registerPatient(request)));
    }

    @Operation(summary = "درخواست عضویت پزشک", description = "درخواست عضویت پزشک را ثبت می‌کند.")
    @PostMapping("/register/doctor")
    public ResponseEntity<?> registerDoctor(@RequestBody DoctorRegisterRequest request) {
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
        Long userId = currentUserProvider.currentUserId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, "کاربر یافت نشد"));

        String fullName = (user.getFirstName() != null ? user.getFirstName() : "") + " " +
                (user.getLastName() != null ? user.getLastName() : "");
        fullName = fullName.trim();
        if (fullName.isEmpty()) {
            fullName = user.getUsername() != null ? user.getUsername() : "کاربر";
        }

        Long doctorId = null;
        if (user.getRole() == RoleName.DOCTOR) {
            doctorId = doctorRepository.findByUserId(userId).map(Doctor::getId).orElse(null);
        } else if (user.getRole() == RoleName.SECRETARY) {
            doctorId = secretaryRepository.findByUserId(userId)
                    .map(sec -> sec.getDoctor() != null ? sec.getDoctor().getId() : null).orElse(null);
        }

        return ResponseEntity.ok(new AuthMeResponse(user.getId(), user.getRole().name(), fullName, doctorId));
    }
}
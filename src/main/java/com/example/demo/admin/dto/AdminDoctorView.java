package com.example.demo.admin.dto;

import com.example.demo.user.ApprovalStatus;
import java.time.LocalDateTime;

// AdminDoctorView: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
public record AdminDoctorView(
        Long id,
        String fullName,
        String phone,
        String medicalLicenseNo,
        String specialty,
        String clinicName,
        String clinicAddress,
        Short experienceYears,
        String education,
        ApprovalStatus approvalStatus,
        String rejectionReason,
        String deactivationReason,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt
) {}
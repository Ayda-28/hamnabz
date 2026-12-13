package com.example.demo.user.dto;

import com.example.demo.entity.enums.ApprovalStatus;
import java.time.LocalDateTime;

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
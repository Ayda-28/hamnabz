package com.example.demo.user.dto;

import com.example.demo.entity.enums.ApprovalStatus;
import java.time.LocalDateTime;

public class AdminDoctorView {
    private Long id;
    private String fullName;
    private String phone;
    private String medicalLicenseNo;
    private String specialty;
    private String clinicName;
    private Short experienceYears;
    private String education;
    private ApprovalStatus approvalStatus;
    private String rejectionReason;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;

    public AdminDoctorView(Long id, String fullName, String phone, String medicalLicenseNo, String specialty, String clinicName, Short experienceYears, String education, ApprovalStatus approvalStatus, String rejectionReason, LocalDateTime reviewedAt, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.medicalLicenseNo = medicalLicenseNo;
        this.specialty = specialty;
        this.clinicName = clinicName;
        this.experienceYears = experienceYears;
        this.education = education;
        this.approvalStatus = approvalStatus;
        this.rejectionReason = rejectionReason;
        this.reviewedAt = reviewedAt;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getMedicalLicenseNo() { return medicalLicenseNo; }
    public String getSpecialty() { return specialty; }
    public String getClinicName() { return clinicName; }
    public Short getExperienceYears() { return experienceYears; }
    public String getEducation() { return education; }
    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
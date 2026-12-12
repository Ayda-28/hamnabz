/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.dto;

/**
 *
 * @author Parand
 */
public class LoginResponse {
    private String token;
    private String role;
    private Long userId;
    private Long profileId;
    private Long doctorId;
    private String approvalStatus;   // برای پزشکان (PENDING/APPROVED/REJECTED/INACTIVE)
    private String rejectionReason;  // اگر رد شده باشد
    private String fullName;         // نام و نام خانوادگی (B1-3)

    public LoginResponse(String token, String role, Long userId, Long profileId, Long doctorId,
                         String approvalStatus, String rejectionReason, String fullName) {
        this.token = token;
        this.role = role;
        this.userId = userId;
        this.profileId = profileId;
        this.doctorId = doctorId;
        this.approvalStatus = approvalStatus;
        this.rejectionReason = rejectionReason;
        this.fullName = fullName;
    }

    public String getToken() { return token; }
    public String getRole() { return role; }
    public Long getUserId() { return userId; }
    public Long getProfileId() { return profileId; }
    public Long getDoctorId() { return doctorId; }
    public String getApprovalStatus() { return approvalStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public String getFullName() { return fullName; }
}
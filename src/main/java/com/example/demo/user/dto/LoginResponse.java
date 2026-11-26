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
    private Long doctorId; // فیلد جدید برای پزشکان

    public LoginResponse(String token, String role, Long userId, Long profileId, Long doctorId) {
        this.token = token;
        this.role = role;
        this.userId = userId;
        this.profileId = profileId;
        this.doctorId = doctorId;
    }

    // Getters
    public String getToken() { return token; }
    public String getRole() { return role; }
    public Long getUserId() { return userId; }
    public Long getProfileId() { return profileId; }
    public Long getDoctorId() { return doctorId; }
}
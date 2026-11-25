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
    private Long profileId; // اگر بیمار باشد، آیدی پروفایل بیمار؛ اگر پزشک باشد، آیدی پروفایل پزشک

    public LoginResponse(String token, String role, Long userId, Long profileId) {
        this.token = token;
        this.role = role;
        this.userId = userId;
        this.profileId = profileId;
    }

    // Getters
    public String getToken() { return token; }
    public String getRole() { return role; }
    public Long getUserId() { return userId; }
    public Long getProfileId() { return profileId; }
}
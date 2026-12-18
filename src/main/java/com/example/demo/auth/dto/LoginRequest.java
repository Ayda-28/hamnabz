package com.example.demo.auth.dto;

import jakarta.validation.constraints.NotBlank;


public class LoginRequest {
    @NotBlank(message = "نام کاربری یا شماره یا کد ملی الزامی است")
    private String username;
    @NotBlank(message = "رمز عبور الزامی است")
    private String password;

    // Getters and Setters
    // متدهای دریافت و به‌روزرسانی مقادیر فیلدها.
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
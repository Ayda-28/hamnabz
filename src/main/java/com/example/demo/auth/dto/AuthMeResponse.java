package com.example.demo.auth.dto;

// AuthMeResponse: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
public class AuthMeResponse {
    // محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
    private Long id;
    // نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
    private String role;
    private String fullName;
    private Long doctorId;

    public AuthMeResponse(Long id, String role, String fullName, Long doctorId) {
        this.id = id;
        this.role = role;
        this.fullName = fullName;
        this.doctorId = doctorId;
    }

    public Long getId() { return id; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
    public Long getDoctorId() { return doctorId; }
}
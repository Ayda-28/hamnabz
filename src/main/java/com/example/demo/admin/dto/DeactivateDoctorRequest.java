package com.example.demo.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DeactivateDoctorRequest: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
public class DeactivateDoctorRequest {

    @NotBlank(message = "دلیل غیرفعال‌سازی الزامی است")
    @Size(max = 250, message = "دلیل غیرفعال‌سازی حداکثر ۲۵۰ کاراکتر است")
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
    public String reason;
}
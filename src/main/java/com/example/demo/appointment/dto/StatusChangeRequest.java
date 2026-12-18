package com.example.demo.appointment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// StatusChangeRequest: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
public record StatusChangeRequest(
        @NotBlank(message = "وضعیت جدید الزامی است")
        @Pattern(regexp = "COMPLETED|CANCELLED", message = "وضعیت باید COMPLETED یا CANCELLED باشد")
        String status,

        @Size(max = 200, message = "دلیل لغو نباید بیشتر از ۲۰۰ کاراکتر باشد")
        String reason
) {}

package com.example.demo.appointment.dto;

import jakarta.validation.constraints.Size;

// CancelRequest: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
public record CancelRequest(
        @Size(max = 200, message = "دلیل لغو نباید بیشتر از ۲۰۰ کاراکتر باشد")
        String reason
) {}

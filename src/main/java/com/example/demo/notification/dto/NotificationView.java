package com.example.demo.notification.dto;

import java.time.LocalDateTime;

// NotificationView: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
public record NotificationView(
        Long id,
        String type,
        String message,
        Long appointmentId,
        boolean read,
        LocalDateTime createdAt
) {}

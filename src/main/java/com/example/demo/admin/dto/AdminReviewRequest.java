package com.example.demo.admin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// AdminReviewRequest: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
public class AdminReviewRequest {
    @NotNull(message = "وضعیت تأیید الزامی است")
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
    public Boolean approve;

    @Size(max = 250, message = "دلیل رد حداکثر ۲۵۰ کاراکتر است")
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
    public String rejectionReason;
}
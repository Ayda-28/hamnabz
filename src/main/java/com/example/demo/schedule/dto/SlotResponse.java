
package com.example.demo.schedule.dto;


import com.example.demo.schedule.domain.TimeSlot;
import java.time.LocalDateTime;

// SlotResponse: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
public record SlotResponse(Long id, LocalDateTime startAt, LocalDateTime endAt) {
    public static SlotResponse from(TimeSlot s) {
        return new SlotResponse(s.getId(), s.getStartAt(), s.getEndAt());
    }
}
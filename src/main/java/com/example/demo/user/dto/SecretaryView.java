package com.example.demo.user.dto;

import com.example.demo.user.domain.Secretary;
import java.time.LocalDateTime;

// SecretaryView: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
public record SecretaryView(Long id, String fullName, String username, boolean active, LocalDateTime createdAt) {
    public static SecretaryView from(Secretary s) {
        return new SecretaryView(
                s.getId(),
                s.getUser().getFirstName() + " " + s.getUser().getLastName(),
                s.getUser().getUsername(),
                s.getUser().isActive(),
                s.getCreatedAt()
        );
    }
}
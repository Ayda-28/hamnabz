package com.example.demo.user;

// ApprovalStatus: مسئولیت و نقش این جزء را در ساختار سامانه مشخص می‌کند.
public enum ApprovalStatus {
    // وابستگی‌ها و داده‌های این جزء باید با قرارداد لایه‌های مرتبط سازگار بمانند.
    // تغییر این بخش را با توجه به اثر آن بر سایر قابلیت‌ها انجام دهید.

    PENDING,
    APPROVED,
    REJECTED,
    INACTIVE
}

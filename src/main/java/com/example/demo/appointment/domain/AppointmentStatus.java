package com.example.demo.appointment.domain;

// AppointmentStatus: وضعیت و داده‌های اصلی این موجودیت دامنه را نگه می‌دارد.
public enum AppointmentStatus {
    // نگاشت فیلدها به ستون‌های پایگاه داده باید با migrationهای متناظر سازگار باشد.
    // تغییر وضعیت موجودیت می‌تواند بر قواعد و ارتباط‌های سایر بخش‌ها اثر بگذارد.

    RESERVED,
    CANCELLED,
    COMPLETED
}

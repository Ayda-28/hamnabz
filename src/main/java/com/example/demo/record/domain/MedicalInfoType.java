package com.example.demo.record.domain;

// MedicalInfoType: وضعیت و داده‌های اصلی این موجودیت دامنه را نگه می‌دارد.
public enum MedicalInfoType {
    // نگاشت فیلدها به ستون‌های پایگاه داده باید با migrationهای متناظر سازگار باشد.
    // تغییر وضعیت موجودیت می‌تواند بر قواعد و ارتباط‌های سایر بخش‌ها اثر بگذارد.

    DISEASE,
    MEDICATION,
    ALLERGY
}

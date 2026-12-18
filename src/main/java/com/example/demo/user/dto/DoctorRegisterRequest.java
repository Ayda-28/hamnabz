package com.example.demo.user.dto;

import jakarta.validation.constraints.*;

// DoctorRegisterRequest: ساختار تبادل داده برای این سناریو را مشخص می‌کند.
public class DoctorRegisterRequest {

    @NotBlank(message = "نام کاربری نمی‌تواند خالی باشد")
    @Size(max = 50, message = "نام کاربری حداکثر ۵۰ کاراکتر است")
// محدودیت‌های اعتبارسنجی، بخشی از قرارداد ورودی API هستند و نباید بی‌دلیل تضعیف شوند.
    public String username;

    @NotBlank(message = "نام نمی‌تواند خالی باشد")
    @Size(max = 60, message = "نام حداکثر ۶۰ کاراکتر است")
// نام و نوع فیلدها باید با شکل داده‌ای مورد انتظار کلاینت هماهنگ بماند.
    public String firstName;

    @NotBlank(message = "نام خانوادگی نمی‌تواند خالی باشد")
    @Size(max = 60, message = "نام خانوادگی حداکثر ۶۰ کاراکتر است")
    public String lastName;

    @NotBlank(message = "شماره موبایل الزامی است")
    @Pattern(regexp = "^09\\d{9}$", message = "فرمت شماره موبایل صحیح نیست")
    public String phone;

    @NotBlank(message = "رمز عبور نمی‌تواند خالی باشد")
    @Size(min = 8, message = "رمز عبور باید حداقل ۸ کاراکتر باشد")
    public String password;

    @NotBlank(message = "شماره نظام پزشکی الزامی است")
    @Pattern(regexp = "^\\d{5}$", message = "شماره نظام پزشکی باید ۵ رقم عددی باشد")
    public String medicalLicenseNo;

    @NotBlank(message = "تخصص نمی‌تواند خالی باشد")
    @Size(max = 80, message = "تخصص حداکثر ۸۰ کاراکتر است")
    public String specialty;

    @NotBlank(message = "نام مطب نمی‌تواند خالی باشد")
    @Size(max = 120, message = "نام مطب حداکثر ۱۲۰ کاراکتر است")
    public String clinicName;

    @NotBlank(message = "آدرس مطب نمی‌تواند خالی باشد")
    @Size(max = 250, message = "آدرس مطب حداکثر ۲۵۰ کاراکتر است")
    public String clinicAddress;

    @Size(max = 60, message = "شهر حداکثر ۶۰ کاراکتر است")
    public String city;

    @NotNull(message = "سابقه کار نمی‌تواند خالی باشد")
    @Min(value = 0, message = "سابقه کار نمی‌تواند منفی باشد")
    @Max(value = 80, message = "سابقه کار معتبر نیست")
    public Integer experienceYears;

    @NotBlank(message = "مدرک تحصیلی نمی‌تواند خالی باشد")
    @Size(max = 150, message = "مدرک تحصیلی حداکثر ۱۵۰ کاراکتر است")
    public String education;
}
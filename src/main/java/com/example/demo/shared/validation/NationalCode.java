package com.example.demo.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NationalCodeValidator.class)
// NationalCode: مسئولیت و نقش این جزء را در ساختار سامانه مشخص می‌کند.
public @interface NationalCode {
    // وابستگی‌ها و داده‌های این جزء باید با قرارداد لایه‌های مرتبط سازگار بمانند.
    // تغییر این بخش را با توجه به اثر آن بر سایر قابلیت‌ها انجام دهید.

    String message() default "کد ملی نامعتبر است";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
package com.example.demo.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NationalCodeValidator.class)
public @interface NationalCode {
    String message() default "کد ملی نامعتبر است";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
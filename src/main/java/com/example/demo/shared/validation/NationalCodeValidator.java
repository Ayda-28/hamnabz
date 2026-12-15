package com.example.demo.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NationalCodeValidator implements ConstraintValidator<NationalCode, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true; // @NotBlank خودش این را چک می‌کند
        }
        if (!value.matches("\\d{10}")) {
            return false;
        }
        // کدهایی که همه ارقامشان یکسان است (مثل 0000000000) معتبر نیستند
        if (value.chars().distinct().count() == 1) {
            return false;
        }
        // الگوریتم چک‌دیجیت کد ملی
        int[] check = {10, 9, 8, 7, 6, 5, 4, 3, 2};
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += Character.getNumericValue(value.charAt(i)) * check[i];
        }
        int remainder = sum % 11;
        int controlDigit = Character.getNumericValue(value.charAt(9));
        if (remainder < 2) {
            return controlDigit == remainder;
        } else {
            return controlDigit == 11 - remainder;
        }
    }
}
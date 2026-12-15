package com.example.demo.user.dto;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** B3-1: بدون پذیرش رضایت‌نامه، اعتبارسنجی درخواست ثبت‌نام رد می‌شود (در کنترلر یعنی پاسخ ۴۰۰). */
class RegisterRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private RegisterRequest valid() {
        RegisterRequest r = new RegisterRequest();
        r.setPhone("09120000001");
        r.setNationalCode("1234567891");
        r.setFirstName("علی");
        r.setLastName("احمدی");
        r.setPassword("Password123");
        r.setConsentAccepted(true);
        return r;
    }

    @Test
    void requestWithConsentIsValid() {
        assertTrue(validator.validate(valid()).isEmpty());
    }

    @Test
    void requestWithoutConsentIsInvalid() {
        RegisterRequest r = valid();
        r.setConsentAccepted(false);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(r);

        assertEquals(1, violations.size());
        assertEquals("پذیرش رضایت‌نامه الزامی است", violations.iterator().next().getMessage());
    }

    @Test
    void consentFieldMissingFromJsonDefaultsToNotAccepted() {
        RegisterRequest r = new RegisterRequest();
        r.setPhone("09120000001");
        r.setNationalCode("1234567891");
        r.setFirstName("علی");
        r.setLastName("احمدی");
        r.setPassword("Password123");

        assertFalse(r.isConsentAccepted());
        assertFalse(validator.validate(r).isEmpty());
    }

    @Test
    void wrongNationalCodeChecksumIsInvalid() {
        RegisterRequest r = valid();
        r.setNationalCode("1234567890");
        assertTrue(validator.validate(r).stream().anyMatch(v -> "کد ملی نامعتبر است".equals(v.getMessage())));
    }

    @Test
    void repeatedDigitNationalCodeIsInvalid() {
        RegisterRequest r = valid();
        r.setNationalCode("1111111111");
        assertTrue(validator.validate(r).stream().anyMatch(v -> "کد ملی نامعتبر است".equals(v.getMessage())));
    }
}

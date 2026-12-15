package com.example.demo.shared.validation;

import com.example.demo.user.dto.PatientProfileRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** الگوریتم کد ملی: کنترل رقم آخر، رد کد نامعتبر و کدهای تکراری. */
class NationalCodeValidatorTest {

    private final NationalCodeValidator validator = new NationalCodeValidator();

    @Test
    void nullOrEmpty_isLeftToNotBlank() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "1234567891", // باقی‌مانده‌ی ۱
            "0499370899", // باقی‌مانده‌ی ≥ ۲
            "1000000060"  // باقی‌مانده‌ی ۰
    })
    void validCodes_areAccepted(String code) {
        assertTrue(validator.isValid(code, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567890", "1234567892"})
    void wrongControlDigit_isRejected(String code) {
        assertFalse(validator.isValid(code, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0000000000", "1111111111", "2222222222"})
    void repeatedDigits_areRejected(String code) {
        assertFalse(validator.isValid(code, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789", "12345678911", "12345abcde", "123456789 "})
    void wrongLengthOrNonDigits_areRejected(String code) {
        assertFalse(validator.isValid(code, null));
    }

    @Test
    void annotation_isWiredIntoPatientProfileRequest() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator v = factory.getValidator();
            PatientProfileRequest request = new PatientProfileRequest();
            request.setFirstName("علی");
            request.setLastName("رحیمی");
            request.setPhone("09120000005");
            request.setNationalCode("1234567890"); // کنترل نامعتبر

            Set<ConstraintViolation<PatientProfileRequest>> violations = v.validate(request);

            assertTrue(violations.stream()
                    .anyMatch(c -> "کد ملی نامعتبر است".equals(c.getMessage())));
        }
    }
}

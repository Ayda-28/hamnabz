package com.example.demo.record.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VisitRequest(
        @NotBlank(message = "شرح وضعیت بیمار الزامی است")
        @Size(max = 5000, message = "متن بیش از حد طولانی است")
        String patientCondition,

        @Size(max = 5000, message = "متن بیش از حد طولانی است")
        String treatmentActions,

        /** نسخه‌ی ساده‌ی متنی؛ اختیاری. */
        @Size(max = 5000, message = "متن بیش از حد طولانی است")
        String prescriptionText
) {}

package com.example.demo.record.dto;

import com.example.demo.record.domain.MedicalInfoType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MedicalInfoRequest(
        @NotNull(message = "نوع اطلاعات (بیماری، دارو یا حساسیت) الزامی است")
        MedicalInfoType type,

        @NotBlank(message = "عنوان الزامی است")
        @Size(max = 120, message = "عنوان نباید بیشتر از ۱۲۰ کاراکتر باشد")
        String title,

        @Size(max = 500, message = "توضیح نباید بیشتر از ۵۰۰ کاراکتر باشد")
        String note,

        /** فقط برای نوع ALLERGY معنا دارد. */
        boolean drugAllergy
) {}

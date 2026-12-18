package com.example.demo.admin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AdminReviewRequest {
    @NotNull(message = "وضعیت تأیید الزامی است")
    public Boolean approve;

    @Size(max = 250, message = "دلیل رد حداکثر ۲۵۰ کاراکتر است")
    public String rejectionReason;
}
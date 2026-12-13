package com.example.demo.user.dto;

import jakarta.validation.constraints.NotNull;

public class AdminReviewRequest {
    @NotNull(message = "وضعیت تأیید الزامی است")
    public Boolean approve;

    public String rejectionReason;
}
package com.example.demo.user.dto;

import java.time.LocalDateTime;

public record NotificationView(
        Long id,
        String type,
        String message,
        Long appointmentId,
        boolean read,
        LocalDateTime createdAt
) {}

package com.example.demo.schedule.dto;

import java.time.LocalDateTime;

public class AvailableSlotResponse {
    private Long id;
    private LocalDateTime startAt;
    private LocalDateTime endAt;

    public AvailableSlotResponse(Long id, LocalDateTime startAt, LocalDateTime endAt) {
        this.id = id;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    // Getters
    // متدهای دریافت مقادیر فیلدها.
    public Long getId() { return id; }
    public LocalDateTime getStartAt() { return startAt; }
    public LocalDateTime getEndAt() { return endAt; }
}
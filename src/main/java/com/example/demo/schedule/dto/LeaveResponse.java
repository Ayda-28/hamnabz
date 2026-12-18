package com.example.demo.schedule.dto;

import java.time.LocalDate;

public class LeaveResponse {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
    private String createdByName;

    public LeaveResponse(Long id, LocalDate startDate, LocalDate endDate, String createdByName) {
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdByName = createdByName;
    }

    // Getters
    // متدهای دریافت مقادیر فیلدها.
    public Long getId() { return id; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getCreatedByName() { return createdByName; }
}
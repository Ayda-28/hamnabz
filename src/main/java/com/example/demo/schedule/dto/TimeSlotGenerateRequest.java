package com.example.demo.schedule.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TimeSlotGenerateRequest {
    public List<LocalDate> dates;
    public LocalTime startTime;
    public LocalTime endTime;
    public int durationMinutes;
    public Integer maxDailyCapacity;
}
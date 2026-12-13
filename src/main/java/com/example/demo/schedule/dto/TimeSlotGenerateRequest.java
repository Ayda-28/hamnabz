package com.example.demo.schedule.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TimeSlotGenerateRequest {

    @NotEmpty(message = "لیست تاریخ‌ها نمی‌تواند خالی باشد")
    @Size(max = 31, message = "حداکثر ۳۱ روز قابل انتخاب است")
    public List<LocalDate> dates;

    @NotNull(message = "زمان شروع الزامی است")
    public LocalTime startTime;

    @NotNull(message = "زمان پایان الزامی است")
    public LocalTime endTime;

    @Min(value = 5, message = "مدت هر نوبت نباید کمتر از ۵ دقیقه باشد")
    @Max(value = 240, message = "مدت هر نوبت نباید بیشتر از ۲۴۰ دقیقه باشد")
    public int durationMinutes;

    public Integer maxDailyCapacity;

    @AssertTrue(message = "زمان پایان باید بعد از زمان شروع باشد")
    public boolean isEndTimeAfterStartTime() {
        if (startTime == null || endTime == null) return true; // @NotNull خودش خطا می‌دهد
        return endTime.isAfter(startTime);
    }

    @AssertTrue(message = "تاریخ‌ها نباید در گذشته باشند")
    public boolean isDatesNotInPast() {
        if (dates == null || dates.isEmpty()) return true;
        LocalDate today = LocalDate.now();
        return dates.stream().allMatch(d -> d != null && !d.isBefore(today));
    }
}
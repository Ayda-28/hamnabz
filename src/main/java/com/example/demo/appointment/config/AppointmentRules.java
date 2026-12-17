package com.example.demo.appointment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * NFR-24: قوانین نوبت‌دهی که با تغییر تنظیمات (بدون تغییر کد) عوض می‌شوند.
 * مقدارها از app.appointment.* در application.properties خوانده می‌شوند؛
 * مقدار پیش‌فرض اینجا فقط برای وقتی است که تنظیمی نوشته نشده باشد.
 */
@Component
@ConfigurationProperties(prefix = "app.appointment")
public class AppointmentRules {

    /** FR-22: لغو توسط بیمار حداکثر تا این تعداد ساعت پیش از زمان نوبت. */
    private long patientCancelMinHours = 24;

    /** حداقل فاصله‌ی دو نوبت یک بیمار در یک روز (دقیقه). */
    private long patientConflictMinutes = 60;

    /** پزشک حداکثر این‌قدر دقیقه پیش از شروع نوبت می‌تواند آن را «انجام‌شده» کند یا ویزیت ثبت کند. */
    private long completeEarlyMinutes = 60;

    public long getCompleteEarlyMinutes() {
        return completeEarlyMinutes;
    }

    public void setCompleteEarlyMinutes(long completeEarlyMinutes) {
        this.completeEarlyMinutes = completeEarlyMinutes;
    }

    /** آیا زمان شروع نوبت آن‌قدر نزدیک (یا گذشته) است که بتوان آن را انجام‌شده کرد؟ */
    public boolean canComplete(java.time.LocalDateTime startAt, java.time.LocalDateTime now) {
        return !startAt.isAfter(now.plusMinutes(completeEarlyMinutes));
    }

    public long getPatientCancelMinHours() {
        return patientCancelMinHours;
    }

    public void setPatientCancelMinHours(long patientCancelMinHours) {
        this.patientCancelMinHours = patientCancelMinHours;
    }

    public long getPatientConflictMinutes() {
        return patientConflictMinutes;
    }

    public void setPatientConflictMinutes(long patientConflictMinutes) {
        this.patientConflictMinutes = patientConflictMinutes;
    }
}

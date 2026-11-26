/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.dto;

/**
 *
 * @author Parand
 */
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TimeSlotGenerateRequest {
    public List<LocalDate> dates; // فرانت تاریخ‌های میلادی را می‌فرستد
    public LocalTime startTime;   // مثلا 09:00
    public LocalTime endTime;     // مثلا 13:00
    public int durationMinutes;   // مثلا 30
}
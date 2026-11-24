/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.service;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.entity.TimeSlot;
import com.example.demo.schedule.enums.SlotStatus;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.entity.DoctorProfile;
import com.example.demo.user.repository.DoctorProfileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository, 
                           DoctorProfileRepository doctorProfileRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.doctorProfileRepository = doctorProfileRepository;
    }

    // ثبت زمان جدید توسط پزشک (برای مبینا)
    public TimeSlot createTimeSlot(Long doctorId, LocalDateTime startAt, LocalDateTime endAt) {
        DoctorProfile doctor = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));

        if (startAt.isAfter(endAt)) {
            throw new RuntimeException("زمان شروع نمی‌تواند بعد از زمان پایان باشد");
        }

        TimeSlot slot = new TimeSlot();
        slot.setDoctor(doctor);
        slot.setStartAt(startAt);
        slot.setEndAt(endAt);
        slot.setStatus(SlotStatus.AVAILABLE);

        return timeSlotRepository.save(slot);
    }

    // دریافت زمان‌های آزاد یک پزشک (برای نگار و فرانت‌اند)
    public List<TimeSlot> getAvailableSlotsForDoctor(Long doctorId) {
        return timeSlotRepository.findByDoctorIdAndStatus(doctorId, SlotStatus.AVAILABLE);
    }
}
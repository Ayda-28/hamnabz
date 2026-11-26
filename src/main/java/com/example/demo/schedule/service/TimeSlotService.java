/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.service;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.schedule.entity.DoctorLeave;
import com.example.demo.schedule.entity.TimeSlot;
import com.example.demo.schedule.enums.SlotStatus;
import com.example.demo.schedule.repository.DoctorLeaveRepository;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorLeaveRepository doctorLeaveRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository, 
                           DoctorRepository doctorRepository,
                           DoctorLeaveRepository doctorLeaveRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.doctorRepository = doctorRepository;
        this.doctorLeaveRepository = doctorLeaveRepository;
    }

    @Transactional
    public List<TimeSlot> generateSlots(Long doctorId, TimeSlotGenerateRequest request) {
        if (request.durationMinutes <= 0) {
            throw new RuntimeException("مدت زمان هر نوبت باید بزرگتر از صفر باشد");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));

        List<TimeSlot> createdSlots = new ArrayList<>();

        for (LocalDate date : request.dates) {
            List<DoctorLeave> leaves = doctorLeaveRepository
                    .findByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(doctorId, date, date);
            
            if (!leaves.isEmpty()) {
                continue; // اگر مرخصی بود، از این تاریخ رد شو
            }

            LocalTime current = request.startTime;
            while (!current.plusMinutes(request.durationMinutes).isAfter(request.endTime)) {
                LocalDateTime slotStartAt = LocalDateTime.of(date, current);
                
                // بررسی اینکه این زمان از قبل وجود نداشته باشد
                if (!timeSlotRepository.existsByDoctorIdAndStartAt(doctorId, slotStartAt)) {
                    TimeSlot slot = new TimeSlot();
                    slot.setDoctor(doctor);
                    slot.setStartAt(slotStartAt);
                    slot.setEndAt(slotStartAt.plusMinutes(request.durationMinutes));
                    slot.setStatus(SlotStatus.AVAILABLE);
                    createdSlots.add(timeSlotRepository.save(slot));
                }
                
                current = current.plusMinutes(request.durationMinutes);
            }
        }
        return createdSlots;
    }

    @Transactional
    public void addLeave(Long doctorId, LocalDate startDate, LocalDate endDate) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));

        DoctorLeave leave = new DoctorLeave();
        leave.setDoctor(doctor);
        leave.setStartDate(startDate);
        leave.setEndDate(endDate);
        doctorLeaveRepository.save(leave);

        List<TimeSlot> slots = timeSlotRepository.findByDoctorIdAndStartAtBetween(
                doctorId, startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));

        for (TimeSlot slot : slots) {
            if (slot.getStatus() == SlotStatus.AVAILABLE) {
                slot.setStatus(SlotStatus.BLOCKED);
                timeSlotRepository.save(slot);
            }
        }
    }

    public List<TimeSlot> getAvailableSlotsForDoctor(Long doctorId) {
        return timeSlotRepository.findByDoctorIdAndStatus(doctorId, SlotStatus.AVAILABLE);
    }
}
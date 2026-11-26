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
import org.springframework.dao.DataIntegrityViolationException;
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
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));

        List<TimeSlot> createdSlots = new ArrayList<>();

        for (LocalDate date : request.dates) {
            // چک کردن مرخصی
            List<DoctorLeave> leaves = doctorLeaveRepository
                    .findByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(doctorId, date, date);
            
            if (!leaves.isEmpty()) {
                throw new RuntimeException("پزشک در تاریخ " + date + " مرخصی است.");
            }

            LocalTime current = request.startTime;
            while (current.plusMinutes(request.durationMinutes).isBefore(request.endTime) || 
                   current.plusMinutes(request.durationMinutes).equals(request.endTime)) {
                
                TimeSlot slot = new TimeSlot();
                slot.setDoctor(doctor);
                slot.setStartAt(LocalDateTime.of(date, current));
                slot.setEndAt(LocalDateTime.of(date, current.plusMinutes(request.durationMinutes)));
                slot.setStatus(SlotStatus.AVAILABLE);

                try {
                    createdSlots.add(timeSlotRepository.save(slot));
                } catch (DataIntegrityViolationException e) {
                    // اگر زمان تکراری بود، نادیده بگیر و برو بعدی
                    System.out.println("زمان تکراری رد شد: " + slot.getStartAt());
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

        // مسدود کردن زمان‌های آزاد در این بازه
        List<TimeSlot> slots = timeSlotRepository.findByDoctorIdAndStartAtBetween(
                doctorId, 
                startDate.atStartOfDay(), 
                endDate.atTime(LocalTime.MAX)
        );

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
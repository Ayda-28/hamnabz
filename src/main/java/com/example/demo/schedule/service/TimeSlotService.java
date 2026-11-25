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
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TimeSlotService {
    private final TimeSlotRepository timeSlotRepository;
    private final DoctorRepository doctorRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository, DoctorRepository doctorRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.doctorRepository = doctorRepository;
    }

    public TimeSlot createTimeSlot(Long doctorId, LocalDateTime startAt, LocalDateTime endAt) {
        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));
        TimeSlot slot = new TimeSlot();
        slot.setDoctor(doctor);
        slot.setStartAt(startAt);
        slot.setEndAt(endAt);
        return timeSlotRepository.save(slot);
    }

    public List<TimeSlot> getAvailableSlotsForDoctor(Long doctorId) {
        return timeSlotRepository.findByDoctorIdAndStatus(doctorId, SlotStatus.AVAILABLE);
    }
}
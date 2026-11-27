package com.example.demo.schedule.service;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.DoctorLeave;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.SlotStatus;
import com.example.demo.repository.DoctorLeaveRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.TimeSlotRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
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
    private final UserRepository userRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository,
                           DoctorRepository doctorRepository,
                           DoctorLeaveRepository doctorLeaveRepository,
                           UserRepository userRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.doctorRepository = doctorRepository;
        this.doctorLeaveRepository = doctorLeaveRepository;
        this.userRepository = userRepository;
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
            long leaves = doctorLeaveRepository.countOverlapping(
                    doctorId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());

            if (leaves > 0) {
                continue; // اگر مرخصی بود، از این تاریخ رد شو
            }

            LocalTime current = request.startTime;
            while (!current.plusMinutes(request.durationMinutes).isAfter(request.endTime)) {
                LocalDateTime slotStartAt = LocalDateTime.of(date, current);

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
    public void addLeave(Long doctorId, Long actorUserId, LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new RuntimeException("تاریخ پایان مرخصی نمی‌تواند قبل از تاریخ شروع باشد");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new RuntimeException("کاربر یافت نشد"));

        LocalDateTime from = startDate.atStartOfDay();
        LocalDateTime to = endDate.plusDays(1).atStartOfDay(); // پایان بازه (غیرشامل)

        DoctorLeave leave = new DoctorLeave();
        leave.setDoctor(doctor);
        leave.setStartAt(from);
        leave.setEndAt(to);
        leave.setCreatedBy(actor);
        doctorLeaveRepository.save(leave);

        // فقط زمان‌های آزاد مسدود می‌شوند؛ نوبت‌های رزروشده حذف نمی‌شوند
        List<TimeSlot> slots = timeSlotRepository.findByDoctorIdAndStartAtBetweenOrderByStartAt(doctorId, from, to);
        for (TimeSlot slot : slots) {
            if (slot.getStatus() == SlotStatus.AVAILABLE && slot.getStartAt().isBefore(to)) {
                slot.setStatus(SlotStatus.BLOCKED);
                timeSlotRepository.save(slot);
            }
        }
    }

    public List<TimeSlot> getAvailableSlotsForDoctor(Long doctorId) {
        return timeSlotRepository.findByDoctorIdAndStatus(doctorId, SlotStatus.AVAILABLE);
    }
}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.appointment.service;

/**
 *
 * @author Parand
 */
import com.example.demo.entity.Appointment;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.enums.AppointmentStatus;
import com.example.demo.entity.enums.SlotStatus;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.TimeSlotRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.service.AuditLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * سرویس مشترک لغو نوبت (B2-1).
 * همه‌ی مسیرهای لغو (بیمار، پزشک، منشی، غیرفعال‌سازی پزشک، حذف حساب)
 * از این سرویس استفاده می‌کنند تا منطق یکسان بماند.
 */
@Service
public class AppointmentCancellationService {

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public AppointmentCancellationService(AppointmentRepository appointmentRepository,
                                          TimeSlotRepository timeSlotRepository,
                                          UserRepository userRepository,
                                          AuditLogService auditLogService) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * لغو نوبت: ثبت cancelledBy/At/Reason، آزاد/مسدود کردن اسلات، و audit.
     *
     * @param appointment  نوبت برای لغو
     * @param actorUserId  کاربری که لغو می‌کند
     * @param reason       دلیل (اختیاری)
     * @param slotAfter    وضعیت اسلات بعد از لغو (AVAILABLE یا BLOCKED)
     * @param roleTag      برچسب نقش برای audit ("PATIENT", "SECRETARY", "DOCTOR_OR_SECRETARY", ...)
     */
    @Transactional
    public void cancel(Appointment appointment, Long actorUserId, String reason,
                       SlotStatus slotAfter, String roleTag) {
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledBy(userRepository.getReferenceById(actorUserId));
        appointment.setCancelledAt(LocalDateTime.now());
        appointment.setCancelReason(reason == null || reason.isBlank() ? null : reason.trim());
        appointmentRepository.save(appointment);

        TimeSlot slot = appointment.getSlot();
        if (slot.getStatus() == SlotStatus.BOOKED) {
            slot.setStatus(slotAfter);
            timeSlotRepository.save(slot);
        }

        auditLogService.log(actorUserId, appointment.getPatient().getId(),
                AuditLogService.CANCEL_APPOINTMENT, "appointment", appointment.getId(),
                "by=" + roleTag);
    }
}
package com.example.demo.appointment.service;

import com.example.demo.appointment.config.AppointmentRules;
import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.audit.service.AuditLogService;
import com.example.demo.notification.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * مشاهده و لغو نوبت‌ها توسط بیمار، و فهرست نوبت‌ها و تغییر وضعیت توسط پزشک.
 */
@Service
public class AppointmentQueryService {

    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final AppointmentCancellationService cancellationService;
    private final AppointmentRules rules;

    public AppointmentQueryService(AppointmentRepository appointmentRepository,
                                   NotificationService notificationService,
                                   AuditLogService auditLogService,
                                   AppointmentCancellationService cancellationService,
                                   AppointmentRules rules) {
        this.appointmentRepository = appointmentRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.cancellationService = cancellationService;
        this.rules = rules;
    }

    // ---------------- بیمار
    @Transactional(readOnly = true)
    public Page<AppointmentView> myAppointments(Long patientId, Pageable pageable) {
        return appointmentRepository.findByPatientId(patientId, pageable).map(this::toView);
    }

    @Transactional
    public void cancelByPatient(Long appointmentId, Long patientId, Long userId, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(a -> a.getPatient().getId().equals(patientId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "نوبت یافت نشد"));
        requireReserved(appointment);

        if (Duration.between(LocalDateTime.now(), appointment.getSlot().getStartAt()).toHours()
                < rules.getPatientCancelMinHours()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "لغو نوبت فقط تا " + rules.getPatientCancelMinHours() + " ساعت پیش از زمان آن ممکن است");
        }
        cancellationService.cancel(appointment, userId, reason, SlotStatus.AVAILABLE, "PATIENT");

        notificationService.createNotification(appointment.getSlot().getDoctor().getUser(), appointment,
                "APPOINTMENT_CANCELLED", "یکی از نوبت‌های شما توسط بیمار لغو شد");
    }

    // ---------------- پزشک / منشی
    @Transactional(readOnly = true)
    public Page<AppointmentView> doctorAppointments(Long doctorId, Pageable pageable) {
        return appointmentRepository.findBySlotDoctorId(doctorId, pageable).map(this::toView);
    }

    @Transactional
    public void changeStatusByDoctor(Long appointmentId, Long doctorId, Long userId, String newStatus, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(a -> a.getSlot().getDoctor().getId().equals(doctorId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "نوبت یافت نشد"));
        requireReserved(appointment);

        switch (newStatus) {
            case "COMPLETED" -> {
                if (!rules.canComplete(appointment.getSlot().getStartAt(), LocalDateTime.now())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "هنوز زمان این نوبت نرسیده و نمی‌توان آن را انجام‌شده کرد");
                }
                appointment.setStatus(AppointmentStatus.COMPLETED);
                appointmentRepository.save(appointment);
                auditLogService.log(userId, appointment.getPatient().getId(),
                        AuditLogService.COMPLETE_APPOINTMENT, "appointment", appointment.getId(), null);
            }
            case "CANCELLED" -> {
                if (appointment.getSlot().getStartAt().isBefore(LocalDateTime.now())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "این نوبت گذشته است و قابل لغو نیست");
                }
                cancellationService.cancel(appointment, userId, reason,
                        SlotStatus.AVAILABLE, "DOCTOR_OR_SECRETARY");
                notificationService.createNotification(appointment.getPatient().getUser(), appointment,
                        "APPOINTMENT_CANCELLED", "نوبت شما توسط پزشک لغو شد");
            }
            default ->
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "وضعیت نامعتبر است");
        }
    }

    /** FR-29: لغو نوبتِ پزشک توسط منشی؛ فقط نوبت رزروشده‌ی آینده. */
    @Transactional
    public void cancelBySecretary(Long appointmentId, Long doctorId, Long userId, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(a -> a.getSlot().getDoctor().getId().equals(doctorId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "نوبت یافت نشد"));
        requireReserved(appointment);
        if (appointment.getSlot().getStartAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "این نوبت گذشته است و قابل لغو نیست");
        }
        cancellationService.cancel(appointment, userId, reason, SlotStatus.AVAILABLE, "SECRETARY");
        notificationService.createNotification(appointment.getPatient().getUser(), appointment,
                "APPOINTMENT_CANCELLED", "نوبت شما توسط مرکز لغو شد");
    }

    // ---------------- کمکی
    private void requireReserved(Appointment appointment) {
        if (appointment.getStatus() != AppointmentStatus.RESERVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "وضعیت این نوبت دیگر قابل تغییر نیست");
        }
    }

    private AppointmentView toView(Appointment a) {
        TimeSlot slot = a.getSlot();
        var doctorUser = slot.getDoctor().getUser();
        var patientUser = a.getPatient().getUser();
        return new AppointmentView(
                a.getId(),
                slot.getStartAt(),
                slot.getEndAt(),
                slot.getDoctor().getId(),
                doctorUser.getFirstName() + " " + doctorUser.getLastName(),
                a.getPatient().getId(),
                patientUser.getFirstName() + " " + patientUser.getLastName(),
                patientUser.getPhone(),
                a.getStatus().name());
    }
}
package com.example.demo.appointment.service;

import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.enums.AppointmentStatus;
import com.example.demo.entity.enums.SlotStatus;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.TimeSlotRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.service.AuditLogService;
import com.example.demo.user.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * مشاهده و لغو نوبت‌ها توسط بیمار، و فهرست نوبت‌ها و تغییر وضعیت توسط پزشک.
 */
@Service
public class AppointmentQueryService {

    /**
     * FR-22: لغو توسط بیمار تا ۲۴ ساعت پیش از زمان نوبت.
     */
    public static final long PATIENT_CANCEL_MIN_HOURS = 24;

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public AppointmentQueryService(AppointmentRepository appointmentRepository,
            TimeSlotRepository timeSlotRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            AuditLogService auditLogService) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    // ---------------- بیمار
    @Transactional(readOnly = true)
    public List<AppointmentView> myAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(patientId).stream()
                .map(this::toView).toList();
    }

    @Transactional
    public void cancelByPatient(Long appointmentId, Long patientId, Long userId, String reason) {
        // نوبت دیگران «یافت نشد» می‌دهد تا وجودش فاش نشود.
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(a -> a.getPatient().getId().equals(patientId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "نوبت یافت نشد"));
        requireReserved(appointment);

        if (Duration.between(LocalDateTime.now(), appointment.getSlot().getStartAt()).toHours()
                < PATIENT_CANCEL_MIN_HOURS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "لغو نوبت فقط تا " + PATIENT_CANCEL_MIN_HOURS + " ساعت پیش از زمان آن ممکن است");
        }
        cancel(appointment, userId, reason, "PATIENT");

        // اعلان درون‌سیستمی به پزشک
        notificationService.createNotification(appointment.getSlot().getDoctor().getUser(), appointment,
                "APPOINTMENT_CANCELLED", "یکی از نوبت‌های شما توسط بیمار لغو شد");
    }

    // ---------------- پزشک / منشی
    @Transactional(readOnly = true)
    public List<AppointmentView> doctorAppointments(Long doctorId) {
        return appointmentRepository.findBySlotDoctorIdOrderBySlotStartAtDesc(doctorId).stream()
                .map(this::toView).toList();
    }

    @Transactional
    public void changeStatusByDoctor(Long appointmentId, Long doctorId, Long userId, String newStatus, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(a -> a.getSlot().getDoctor().getId().equals(doctorId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "نوبت یافت نشد"));
        requireReserved(appointment);

        switch (newStatus) {
            case "COMPLETED" -> {
                appointment.setStatus(AppointmentStatus.COMPLETED);
                appointmentRepository.save(appointment);
                // FR-47: تغییر وضعیت نوبت
                auditLogService.log(userId, appointment.getPatient().getId(),
                        AuditLogService.COMPLETE_APPOINTMENT, "appointment", appointment.getId(), null);
            }
            case "CANCELLED" -> {
                if (appointment.getSlot().getStartAt().isBefore(LocalDateTime.now())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "این نوبت گذشته است و قابل لغو نیست");
                }
                cancel(appointment, userId, reason, "DOCTOR_OR_SECRETARY");
                notificationService.createNotification(appointment.getPatient().getUser(), appointment,
                        "APPOINTMENT_CANCELLED", "نوبت شما توسط پزشک لغو شد");
            }
            default ->
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "وضعیت نامعتبر است");
        }
    }

    /**
     * FR-29: لغو نوبتِ پزشک توسط منشی؛ فقط نوبت رزروشده‌ی آینده.
     */
    @Transactional
    public void cancelBySecretary(Long appointmentId, Long doctorId, Long userId, String reason) {
        // نوبت پزشک دیگر «یافت نشد» می‌دهد تا وجودش فاش نشود.
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(a -> a.getSlot().getDoctor().getId().equals(doctorId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "نوبت یافت نشد"));
        requireReserved(appointment);
        if (appointment.getSlot().getStartAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "این نوبت گذشته است و قابل لغو نیست");
        }
        cancel(appointment, userId, reason, "SECRETARY"); // زمان دوباره آزاد می‌شود
        notificationService.createNotification(appointment.getPatient().getUser(), appointment,
                "APPOINTMENT_CANCELLED", "نوبت شما توسط مرکز لغو شد");
    }

    // ---------------- کمکی
    private void requireReserved(Appointment appointment) {
        if (appointment.getStatus() != AppointmentStatus.RESERVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "وضعیت این نوبت دیگر قابل تغییر نیست");
        }
    }

    /**
     * نوبت را لغو می‌کند و زمانِ رزروشده را دوباره برای رزرو آزاد می‌کند.
     */
    private void cancel(Appointment appointment, Long userId, String reason, String cancelledByRole) {
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledBy(userRepository.getReferenceById(userId));
        appointment.setCancelledAt(LocalDateTime.now()); // قید ck_appt_cancel_consistency
        appointment.setCancelReason(reason == null || reason.isBlank() ? null : reason.trim());
        appointmentRepository.save(appointment);

        TimeSlot slot = appointment.getSlot();
        if (slot.getStatus() == SlotStatus.BOOKED) {
            slot.setStatus(SlotStatus.AVAILABLE);
            timeSlotRepository.save(slot);
        }

        // FR-47: لغو نوبت (چه کسی لغو کرد در details می‌آید)
        auditLogService.log(userId, appointment.getPatient().getId(),
                AuditLogService.CANCEL_APPOINTMENT, "appointment", appointment.getId(),
                "by=" + cancelledByRole);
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

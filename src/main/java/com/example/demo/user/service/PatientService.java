package com.example.demo.user.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.notification.service.NotificationService;
import com.example.demo.appointment.service.AppointmentCancellationService;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Patient;
import com.example.demo.user.User;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.user.dto.PatientProfileRequest;
import com.example.demo.user.dto.PatientProfileResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentCancellationService cancellationService;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public PatientService(PatientRepository patientRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          AppointmentRepository appointmentRepository,
                          AppointmentCancellationService cancellationService,
                          NotificationService notificationService,
                          AuditLogService auditLogService) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.appointmentRepository = appointmentRepository;
        this.cancellationService = cancellationService;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public PatientProfileResponse updateProfile(Long userId, PatientProfileRequest request) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));

        User user = patient.getUser();

        if (!patient.getNationalCode().equals(request.getNationalCode())) {
            if (patientRepository.existsByNationalCode(request.getNationalCode())) {
                throw new BusinessException(HttpStatus.CONFLICT, "کد ملی وارد شده متعلق به بیمار دیگری است");
            }
        }

        if (request.getPhone() != null && !request.getPhone().equals(user.getPhone())
                && userRepository.existsByPhone(request.getPhone())) {
            throw new BusinessException(HttpStatus.CONFLICT, "شماره موبایل تکراری است");
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        patient.setNationalCode(request.getNationalCode());

        userRepository.save(user);
        patientRepository.save(patient);

        return new PatientProfileResponse(
                patient.getId(),
                user.getFirstName(),
                user.getLastName(),
                patient.getNationalCode(),
                user.getPhone()
        );
    }

    public PatientProfileResponse getProfile(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));
        User user = patient.getUser();
        return new PatientProfileResponse(
                patient.getId(),
                user.getFirstName(),
                user.getLastName(),
                patient.getNationalCode(),
                user.getPhone()
        );
    }

    /**
     * B1-11: حذف نرم حساب بیمار.
     *  - تطبیق رمز با BCrypt (در صورت اشتباه ۴۰۰)
     *  - غیرفعال کردن کاربر و ثبت deletedAt
     *  - لغو نوبت‌های RESERVED آینده با AppointmentCancellationService
     *  - اعلان برای پزشک هر نوبت
     *  - ثبت AuditLog
     *  - حفظ ردیف‌های نوبت و ویزیت
     */
    @Transactional
    public void deleteAccount(Long userId, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "کاربر یافت نشد"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "رمز عبور صحیح نیست");
        }

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));

        LocalDateTime now = LocalDateTime.now();

        // ۱. غیرفعال‌سازی و حذف نرم کاربر
        user.setActive(false);
        user.setDeletedAt(now);
        userRepository.save(user);

        // ۲. لغو نوبت‌های RESERVED آینده
        List<Appointment> upcoming = appointmentRepository
                .findByPatientIdAndStatusAndSlotStartAtAfter(patient.getId(), AppointmentStatus.RESERVED, now);
        for (Appointment appt : upcoming) {
            Long doctorUserId = appt.getSlot().getDoctor().getUser().getId();
            // لغو با slotAfter=AVAILABLE چون حساب حذف شده و اسلات باید آزاد شود
            cancellationService.cancel(appt, userId, "حذف حساب بیمار", SlotStatus.AVAILABLE, "PATIENT");
            notificationService.createNotification(doctorUserId,
                    "نوبت آینده‌ی یک بیمار به دلیل حذف حساب او لغو شد.");
        }

        // ۳. ثبت رویداد حساس
        auditLogService.log(userId, patient.getId(),
                AuditLogService.DELETE_ACCOUNT, "patient", patient.getId(),
                "upcoming_cancelled=" + upcoming.size());
    }
}
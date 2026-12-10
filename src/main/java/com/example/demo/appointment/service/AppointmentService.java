package com.example.demo.appointment.service;

import com.example.demo.common.BusinessException;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Patient;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.AppointmentStatus;
import com.example.demo.entity.enums.SlotStatus;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.TimeSlotRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              TimeSlotRepository timeSlotRepository,
                              PatientRepository patientRepository,
                              UserRepository userRepository,
                              NotificationService notificationService) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public String bookAppointment(Long userId, Long slotId) {
        // قفل ردیف: دو بیمار نمی‌توانند هم‌زمان یک زمان را بگیرند
        TimeSlot slot = timeSlotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new BusinessException("زمان یافت نشد"));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new BusinessException("این زمان قبلاً رزرو شده یا مسدود است");
        }

        if (slot.getStartAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("این زمان گذشته است");
        }

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("بیمار یافت نشد"));

        // قانون تداخل: بیمار دو نوبت با فاصله کمتر از 1 ساعت در یک روز نداشته باشد
        List<Appointment> patientAppointments =
                appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(patient.getId());
        for (Appointment appt : patientAppointments) {
            if (appt.getStatus() == AppointmentStatus.RESERVED) {
                if (appt.getSlot().getStartAt().toLocalDate().equals(slot.getStartAt().toLocalDate())) {
                    long diffInMinutes = Math.abs(
                            Duration.between(appt.getSlot().getStartAt(), slot.getStartAt()).toMinutes());
                    if (diffInMinutes < 60) {
                        throw new BusinessException("شما در همین روز نوبت دیگری با فاصله کمتر از یک ساعت دارید.");
                    }
                }
            }
        }

        User bookedBy = userRepository.findById(userId).orElseThrow();

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setSlot(slot);
        appointment.setBookedBy(bookedBy);
        appointment.setStatus(AppointmentStatus.RESERVED);

        slot.setStatus(SlotStatus.BOOKED);
        timeSlotRepository.save(slot);
        appointmentRepository.save(appointment);

        // اعلان برای بیمار
        notificationService.createNotification(userId, "نوبت شما با موفقیت رزرو شد.");

        // اعلان برای پزشک
        Long doctorUserId = slot.getDoctor().getUser().getId();
        notificationService.createNotification(doctorUserId, "یک نوبت جدید برای شما ثبت شد.");

        return "نوبت با موفقیت رزرو شد";
    }
}
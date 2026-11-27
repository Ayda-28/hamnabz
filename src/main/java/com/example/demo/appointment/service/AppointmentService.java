/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.appointment.service;

/**
 *
 * @author Parand
 */
import com.example.demo.appointment.entity.Appointment;
import com.example.demo.appointment.enums.AppointmentStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.schedule.entity.TimeSlot;
import com.example.demo.schedule.enums.SlotStatus;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.entity.Patient;
import com.example.demo.user.entity.User;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.user.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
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
        TimeSlot slot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("زمان یافت نشد"));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new RuntimeException("این زمان قبلاً رزرو شده یا مسدود است");
        }

        if (slot.getStartAt().isBefore(java.time.LocalDateTime.now())) {
            throw new RuntimeException("این زمان گذشته است");
        }

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("بیمار یافت نشد"));

        // قانون تداخل: بیمار دو نوبت با فاصله کمتر از 1 ساعت در یک روز نداشته باشد
        List<Appointment> patientAppointments = appointmentRepository.findByPatientId(patient.getId());
        for (Appointment appt : patientAppointments) {
            if (appt.getStatus() == AppointmentStatus.RESERVED) {
                // چک می‌کنیم که تاریخ نوبت قبلی با تاریخ نوبت جدید یکی باشد
                if (appt.getSlot().getStartAt().toLocalDate().equals(slot.getStartAt().toLocalDate())) {
                    long diffInMinutes = Math.abs(Duration.between(appt.getSlot().getStartAt(), slot.getStartAt()).toMinutes());
                    if (diffInMinutes < 60) {
                        throw new RuntimeException("شما در همین روز نوبت دیگری با فاصله کمتر از یک ساعت دارید.");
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

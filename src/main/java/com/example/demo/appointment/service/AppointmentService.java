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
import com.example.demo.user.entity.DoctorProfile;
import com.example.demo.user.entity.PatientProfile;
import com.example.demo.user.repository.DoctorProfileRepository;
import com.example.demo.user.repository.PatientProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              TimeSlotRepository timeSlotRepository,
                              PatientProfileRepository patientProfileRepository,
                              DoctorProfileRepository doctorProfileRepository) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
    }

    @Transactional // بسیار مهم: اگر خطایی رخ دهد، همه تغییرات برگشت می‌خورند
    public String bookAppointment(Long patientId, Long slotId, String createdBy) {
        
        // ۱. پیدا کردن زمان مورد نظر
        TimeSlot slot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("زمان مورد نظر یافت نشد"));

        // ۲. بررسی آزاد بودن زمان
        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new RuntimeException("این زمان قبلاً رزرو شده یا مسدود است");
        }

        // ۳. پیدا کردن بیمار و پزشک
        PatientProfile patient = patientProfileRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("بیمار یافت نشد"));
        
        DoctorProfile doctor = slot.getDoctor();

        // ۴. ساخت نوبت
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setSlot(slot);
        appointment.setStatus(AppointmentStatus.RESERVED);
        appointment.setCreatedBy(createdBy);
        appointment.setCreatedAt(LocalDateTime.now());

        // ۵. تغییر وضعیت زمان به رزرو شده
        slot.setStatus(SlotStatus.BOOKED);
        timeSlotRepository.save(slot); // اینجا @Version چک می‌کند که کسی هم‌زمان این را تغییر نداده باشد

        // ۶. ذخیره نوبت
        appointmentRepository.save(appointment);

        return "نوبت با موفقیت رزرو شد";
    }
}
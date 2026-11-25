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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, TimeSlotRepository timeSlotRepository, 
                              PatientRepository patientRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public String bookAppointment(Long userId, Long slotId) {
        TimeSlot slot = timeSlotRepository.findById(slotId).orElseThrow(() -> new RuntimeException("زمان یافت نشد"));
        if (slot.getStatus() != SlotStatus.AVAILABLE) throw new RuntimeException("این زمان رزرو شده است");

        Patient patient = patientRepository.findByUserId(userId).orElseThrow(() -> new RuntimeException("بیمار یافت نشد"));
        User bookedBy = userRepository.findById(userId).orElseThrow();

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setSlot(slot);
        appointment.setBookedBy(bookedBy);
        appointment.setStatus(AppointmentStatus.RESERVED);

        slot.setStatus(SlotStatus.BOOKED);
        timeSlotRepository.save(slot);
        appointmentRepository.save(appointment);

        return "نوبت با موفقیت رزرو شد";
    }
}
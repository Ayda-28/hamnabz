package com.example.demo.access.service;

import com.example.demo.user.repository.AccessRevocationRepository;
import com.example.demo.appointment.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * «بیمار مرتبط»: بیماری که با پزشک نوبت فعال آینده دارد یا نوبتش انجام شده،
 * مشروط بر اینکه دسترسی آن پزشک را لغو نکرده باشد.
 */
@Service
public class RelatedPatientChecker {

    private final AppointmentRepository appointmentRepository;
    private final AccessRevocationRepository accessRevocationRepository;

    public RelatedPatientChecker(AppointmentRepository appointmentRepository,
                                 AccessRevocationRepository accessRevocationRepository) {
        this.appointmentRepository = appointmentRepository;
        this.accessRevocationRepository = accessRevocationRepository;
    }

    /**
     * اگر بیمار دسترسی این پزشک را لغو کرده باشد (و هنوز بازیابی نشده)، همیشه false است.
     * در غیر این صورت، بیمار فقط وقتی مرتبط است که نوبت رزروشدهٔ آینده یا نوبت انجام‌شده
     * با همان پزشک داشته باشد. این بررسی در هر درخواست دوباره انجام می‌شود، پس
     * لغو دسترسی بیمار بلافاصله اعمال می‌شود (NFR-08).
     */
    public boolean isRelatedPatient(Long doctorId, Long patientId) {
        if (accessRevocationRepository.existsByPatientIdAndDoctorIdAndRestoredAtIsNull(patientId, doctorId)) {
            return false;
        }
        return appointmentRepository.countRelatedAppointments(doctorId, patientId, LocalDateTime.now()) > 0;
    }
}

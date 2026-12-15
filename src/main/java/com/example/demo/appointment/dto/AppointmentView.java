package com.example.demo.appointment.dto;

import com.example.demo.appointment.domain.Appointment;
import com.example.demo.schedule.domain.TimeSlot;
import java.time.LocalDateTime;

public record AppointmentView(
        Long id,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Long doctorId,
        String doctorName,
        Long patientId,
        String patientName,
        String patientPhone,
        String status
        ) {

    /**
     * تبدیل نوبت به نمای خروجی؛ باید داخل تراکنش صدا زده شود (رابطه‌ها lazy
     * هستند).
     */
    public static AppointmentView from(Appointment a) {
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

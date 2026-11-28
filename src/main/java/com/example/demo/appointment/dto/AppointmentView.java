package com.example.demo.appointment.dto;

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
) {}

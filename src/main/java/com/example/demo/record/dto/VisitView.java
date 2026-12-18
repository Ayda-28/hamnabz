package com.example.demo.record.dto;

import java.time.LocalDateTime;

/** آخرین نسخه‌ی ویزیت و نسخه‌ی دارو. */
public record VisitView(
        Long visitId,
        Long appointmentId,
        LocalDateTime visitAt,
        Long doctorId,
        String doctorName,
        Long patientId,
        int versionNo,
        String patientCondition,
        String treatmentActions,
        String prescriptionText,
        LocalDateTime updatedAt
) {}

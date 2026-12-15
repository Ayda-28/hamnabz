package com.example.demo.user.dto;

import com.example.demo.user.domain.MedicalInfo;
import com.example.demo.user.MedicalInfoType;
import java.time.LocalDateTime;

public record MedicalInfoResponse(
        Long id,
        MedicalInfoType type,
        String title,
        String note,
        boolean drugAllergy,
        LocalDateTime updatedAt
) {
    public static MedicalInfoResponse from(MedicalInfo m) {
        return new MedicalInfoResponse(m.getId(), m.getType(), m.getTitle(), m.getNote(),
                m.isDrugAllergy(), m.getUpdatedAt());
    }
}

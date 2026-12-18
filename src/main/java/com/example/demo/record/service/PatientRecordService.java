package com.example.demo.record.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.access.service.RelatedPatientChecker;
import com.example.demo.record.repository.MedicalInfoRepository;
import com.example.demo.record.dto.MedicalInfoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** مشاهده‌ی اطلاعات پزشکی بیمار توسط پزشک (فقط بیمار مرتبط، با ثبت لاگ دسترسی). */
@Service
public class PatientRecordService {

    private final RelatedPatientChecker relatedPatientChecker;
    private final MedicalInfoRepository medicalInfoRepository;
    private final AuditLogService auditLogService;

    public PatientRecordService(RelatedPatientChecker relatedPatientChecker,
                                MedicalInfoRepository medicalInfoRepository,
                                AuditLogService auditLogService) {
        this.relatedPatientChecker = relatedPatientChecker;
        this.medicalInfoRepository = medicalInfoRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public List<MedicalInfoResponse> viewMedicalInfo(Long doctorUserId, Long doctorId, Long patientId) {
        if (!relatedPatientChecker.isRelatedPatient(doctorId, patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "شما به پرونده‌ی این بیمار دسترسی ندارید");
        }
        List<MedicalInfoResponse> result = medicalInfoRepository.findByPatientId(patientId).stream()
                .map(MedicalInfoResponse::from).toList();
        auditLogService.log(doctorUserId, patientId, "VIEW_MEDICAL_INFO", "patient", patientId, null);
        return result;
    }
}

package com.example.demo.user.service;

import com.example.demo.entity.AuditLog;
import com.example.demo.repository.AuditLogRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ثبت رویدادهای حساس (مثل دیدن پرونده‌ی بیمار توسط پزشک) در جدول audit_logs. */
@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;

    public AuditLogService(AuditLogRepository auditLogRepository,
                           UserRepository userRepository,
                           PatientRepository patientRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional
    public void log(Long actorUserId, Long targetPatientId, String action,
                    String entityType, Long entityId, String details) {
        AuditLog entry = new AuditLog();
        entry.setActorUser(actorUserId == null ? null : userRepository.getReferenceById(actorUserId));
        entry.setTargetPatient(targetPatientId == null ? null : patientRepository.getReferenceById(targetPatientId));
        entry.setAction(action);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setDetails(details);
        auditLogRepository.save(entry);
    }
}

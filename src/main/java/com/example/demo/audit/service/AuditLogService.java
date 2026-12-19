package com.example.demo.audit.service;

import com.example.demo.audit.domain.AuditLog;
import com.example.demo.audit.repository.AuditLogRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ثبت رویدادهای حساس (FR-47) همراه با کاربر انجام‌دهنده و زمان در جدول audit_logs:
 * مشاهده‌ی اطلاعات پزشکی، ثبت نسخه، تغییر یا لغو نوبت، تغییر برنامه‌ی حضور،
 * و تأیید/رد/غیرفعال‌سازی پزشک.
 */
@Service
public class AuditLogService {

    // رویدادهای حساس FR-47 (مقدار ستون action در audit_logs؛ حداکثر ۴۰ نویسه)
    public static final String VIEW_MEDICAL_INFO = "VIEW_MEDICAL_INFO";
    public static final String VIEW_VISITS = "VIEW_VISITS";
    public static final String RECORD_VISIT = "RECORD_VISIT";
    public static final String RECORD_PRESCRIPTION = "RECORD_PRESCRIPTION";
    public static final String CANCEL_APPOINTMENT = "CANCEL_APPOINTMENT";
    public static final String COMPLETE_APPOINTMENT = "COMPLETE_APPOINTMENT";
    public static final String GENERATE_SLOTS = "GENERATE_SLOTS";
    public static final String ADD_LEAVE = "ADD_LEAVE";
    public static final String APPROVE_DOCTOR = "APPROVE_DOCTOR";
    public static final String REJECT_DOCTOR = "REJECT_DOCTOR";
    public static final String DEACTIVATE_DOCTOR = "DEACTIVATE_DOCTOR";
    public static final String ACTIVATE_DOCTOR = "ACTIVATE_DOCTOR";
    public static final String DELETE_SLOT = "DELETE_SLOT";
    public static final String CREATE_SECRETARY = "CREATE_SECRETARY";
    /** B1-11: حذف نرم حساب بیمار. */
    public static final String DELETE_ACCOUNT = "DELETE_ACCOUNT";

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
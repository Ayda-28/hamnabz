package com.example.demo.record.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.notification.service.NotificationService;
import com.example.demo.appointment.config.AppointmentRules;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.record.domain.Prescription;
import com.example.demo.record.domain.PrescriptionVersion;
import com.example.demo.user.User;
import com.example.demo.record.domain.Visit;
import com.example.demo.record.domain.VisitVersion;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.record.repository.PrescriptionRepository;
import com.example.demo.record.repository.PrescriptionVersionRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.record.repository.VisitRepository;
import com.example.demo.record.repository.VisitVersionRepository;
import com.example.demo.record.dto.VisitRequest;
import com.example.demo.record.dto.VisitResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** (اولویت پایین) ثبت ویزیت و نسخه‌ی ساده توسط پزشک. هر ویرایش یک نسخه‌ی جدید می‌سازد و بیمار مطلع می‌شود. */
@Service
public class VisitService {

    private final AppointmentRepository appointmentRepository;
    private final VisitRepository visitRepository;
    private final VisitVersionRepository visitVersionRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionVersionRepository prescriptionVersionRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final AppointmentRules rules;

    public VisitService(AppointmentRepository appointmentRepository,
                        VisitRepository visitRepository,
                        VisitVersionRepository visitVersionRepository,
                        PrescriptionRepository prescriptionRepository,
                        PrescriptionVersionRepository prescriptionVersionRepository,
                        UserRepository userRepository,
                        AuditLogService auditLogService,
                        NotificationService notificationService,
                        AppointmentRules rules) {
        this.appointmentRepository = appointmentRepository;
        this.visitRepository = visitRepository;
        this.visitVersionRepository = visitVersionRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionVersionRepository = prescriptionVersionRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
        this.rules = rules;
    }

    /**
     * ویزیت (و در صورت وجود، نسخهٔ متنی) را برای یک نوبت ثبت یا اصلاح می‌کند.
     * <ul>
     *   <li>برای نوبت لغوشده یا نوبتی که زمانش نرسیده ثبت انجام نمی‌شود.</li>
     *   <li>با اولین ثبت، نوبت «انجام‌شده» می‌شود.</li>
     *   <li>هر ثبت یک نسخهٔ جدید می‌سازد و سابقهٔ قبلی از بین نمی‌رود (FR-44).
     *       اگر ویزیت پیش‌تر ثبت شده بود، به بیمار اعلان ویرایش می‌رود.</li>
     *   <li>ثبت ویزیت و نسخه در لاگ رویدادها (audit) می‌آید (FR-47).</li>
     * </ul>
     * @return شناسهٔ ویزیت و شمارهٔ نسخهٔ ویزیت و نسخه (نسخه فقط اگر متن داده شده باشد)
     */
    @Transactional
    public VisitResponse record(Long doctorUserId, Long doctorId, Long appointmentId, VisitRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(a -> a.getSlot().getDoctor().getId().equals(doctorId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "نوبت یافت نشد"));
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "برای نوبت لغوشده ویزیت ثبت نمی‌شود");
        }

        // با ثبت ویزیت، نوبت «انجام‌شده» می‌شود (اگر قبلاً انجام‌شده بود، تغییری نمی‌کند)
        if (appointment.getStatus() == AppointmentStatus.RESERVED) {
            // نوبتی که هنوز زمانش نرسیده نباید «انجام‌شده» شود
            if (!rules.canComplete(appointment.getSlot().getStartAt(), java.time.LocalDateTime.now())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "هنوز زمان این نوبت نرسیده و نمی‌توان برای آن ویزیت ثبت کرد");
            }
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appointment);
        }

        User editor = userRepository.getReferenceById(doctorUserId);
        Visit visit = visitRepository.findByAppointmentId(appointmentId)
                .orElseGet(() -> createVisit(appointment));

        int visitVersionNo = addVisitVersion(visit, request, editor);

        Integer prescriptionVersionNo = null;
        String prescriptionText = blankToNull(request.prescriptionText());
        if (prescriptionText != null) {
            PrescriptionVersion prescriptionVersion = addPrescriptionVersion(visit, prescriptionText, editor);
            prescriptionVersionNo = (int) prescriptionVersion.getVersionNo();
            // FR-47: ثبت (یا اصلاح) نسخه
            auditLogService.log(doctorUserId, appointment.getPatient().getId(),
                    AuditLogService.RECORD_PRESCRIPTION, "prescription",
                    prescriptionVersion.getPrescription().getId(), null);
        }

        auditLogService.log(doctorUserId, appointment.getPatient().getId(), "RECORD_VISIT", "visit", visit.getId(), null);

        // نسخه‌ی بعد از اولی یعنی ویزیت ویرایش شده؛ بیمار باید خبردار شود
        if (visitVersionNo > 1) {
            notifyPatientOfEdit(appointment);
        }

        return new VisitResponse(visit.getId(), visitVersionNo, prescriptionVersionNo);
    }

    private void notifyPatientOfEdit(Appointment appointment) {
        Doctor doctor = appointment.getSlot().getDoctor();
        String doctorName = doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName();
        notificationService.createNotification(
                appointment.getPatient().getUser(),
                appointment,
                "VISIT_EDITED",
                "پزشک " + doctorName + " ویزیت شما را ویرایش کرده است.");
    }

    private Visit createVisit(Appointment appointment) {
        Visit visit = new Visit();
        visit.setAppointment(appointment);
        visit.setDoctor(appointment.getSlot().getDoctor());
        visit.setPatient(appointment.getPatient());
        return visitRepository.save(visit);
    }

    private int addVisitVersion(Visit visit, VisitRequest request, User editor) {
        int next = visitVersionRepository.findFirstByVisitIdOrderByVersionNoDesc(visit.getId())
                .map(v -> v.getVersionNo() + 1)
                .orElse(1);
        VisitVersion version = new VisitVersion();
        version.setVisit(visit);
        version.setVersionNo((short) next);
        version.setPatientCondition(request.patientCondition().trim());
        // ستون treatment_actions در دیتابیس NOT NULL است؛ اگر پزشک چیزی ننوشته، رشته‌ی خالی ذخیره می‌شود
        String actions = blankToNull(request.treatmentActions());
        version.setTreatmentActions(actions == null ? "" : actions);
        version.setEditedBy(editor);
        visitVersionRepository.save(version);
        return next;
    }

    private PrescriptionVersion addPrescriptionVersion(Visit visit, String text, User editor) {
        Prescription prescription = prescriptionRepository.findByVisitId(visit.getId()).stream()
                .findFirst()
                .orElseGet(() -> {
                    Prescription p = new Prescription();
                    p.setVisit(visit);
                    return prescriptionRepository.save(p);
                });
        int next = prescriptionVersionRepository.findFirstByPrescriptionIdOrderByVersionNoDesc(prescription.getId())
                .map(v -> v.getVersionNo() + 1)
                .orElse(1);
        PrescriptionVersion version = new PrescriptionVersion();
        version.setPrescription(prescription);
        version.setVersionNo((short) next);
        version.setPrescriptionText(text);
        version.setEditedBy(editor);
        prescriptionVersionRepository.save(version);
        return version;
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
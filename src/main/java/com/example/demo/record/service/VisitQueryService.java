package com.example.demo.record.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.access.service.RelatedPatientChecker;
import com.example.demo.user.domain.Doctor;
import com.example.demo.record.domain.PrescriptionVersion;
import com.example.demo.record.domain.Visit;
import com.example.demo.record.domain.VisitVersion;
import com.example.demo.record.repository.PrescriptionRepository;
import com.example.demo.record.repository.PrescriptionVersionRepository;
import com.example.demo.record.repository.VisitRepository;
import com.example.demo.record.repository.VisitVersionRepository;
import com.example.demo.record.dto.VisitView;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** مشاهده‌ی ویزیت‌ها (آخرین نسخه‌ی هر ویزیت و نسخه‌ی دارو). */
@Service
public class VisitQueryService {

    private final VisitRepository visitRepository;
    private final VisitVersionRepository visitVersionRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionVersionRepository prescriptionVersionRepository;
    private final RelatedPatientChecker relatedPatientChecker;
    private final AuditLogService auditLogService;

    public VisitQueryService(VisitRepository visitRepository,
                             VisitVersionRepository visitVersionRepository,
                             PrescriptionRepository prescriptionRepository,
                             PrescriptionVersionRepository prescriptionVersionRepository,
                             RelatedPatientChecker relatedPatientChecker,
                             AuditLogService auditLogService) {
        this.visitVersionRepository = visitVersionRepository;
        this.visitRepository = visitRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionVersionRepository = prescriptionVersionRepository;
        this.relatedPatientChecker = relatedPatientChecker;
        this.auditLogService = auditLogService;
    }

    /** پروفایل بیمار: ویزیت‌های خودش. */
    @Transactional(readOnly = true)
    public List<VisitView> forPatient(Long patientId) {
        return toViews(visitRepository.findByPatientIdOrderByCreatedAtDesc(patientId));
    }

    /** صفحه‌ی پرونده‌ی پزشک: فقط بیمار مرتبط، فقط ویزیت‌های خود پزشک، با ثبت لاگ. */
    @Transactional
    public List<VisitView> forDoctor(Long doctorUserId, Long doctorId, Long patientId) {
        if (!relatedPatientChecker.isRelatedPatient(doctorId, patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "شما به پرونده‌ی این بیمار دسترسی ندارید");
        }
        List<VisitView> result = toViews(
                visitRepository.findByDoctorIdAndPatientIdOrderByCreatedAtDesc(doctorId, patientId));
        auditLogService.log(doctorUserId, patientId, "VIEW_VISITS", "patient", patientId, null);
        return result;
    }

    private List<VisitView> toViews(List<Visit> visits) {
        return visits.stream()
                .map(this::toView)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(VisitView::visitAt).reversed())
                .toList();
    }

    private Optional<VisitView> toView(Visit visit) {
        Optional<VisitVersion> latest = visitVersionRepository.findFirstByVisitIdOrderByVersionNoDesc(visit.getId());
        if (latest.isEmpty()) {
            return Optional.empty(); // ویزیتی که هنوز نسخه‌ای ندارد نمایش داده نمی‌شود
        }
        VisitVersion version = latest.get();

        String prescriptionText = prescriptionRepository.findByVisitId(visit.getId()).stream()
                .findFirst()
                .flatMap(p -> prescriptionVersionRepository.findFirstByPrescriptionIdOrderByVersionNoDesc(p.getId()))
                .map(PrescriptionVersion::getPrescriptionText)
                .orElse(null);

        Doctor doctor = visit.getDoctor();
        String doctorName = doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName();

        return Optional.of(new VisitView(
                visit.getId(),
                visit.getAppointment().getId(),
                visit.getAppointment().getSlot().getStartAt(),
                doctor.getId(),
                doctorName,
                visit.getPatient().getId(),
                version.getVersionNo(),
                version.getPatientCondition(),
                version.getTreatmentActions(),
                prescriptionText,
                version.getCreatedAt()));
    }
}

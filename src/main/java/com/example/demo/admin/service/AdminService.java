package com.example.demo.admin.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.admin.dto.AdminDoctorView;
import com.example.demo.admin.dto.AdminReviewRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final AppointmentRepository appointmentRepository;

    public AdminService(DoctorRepository doctorRepository, UserRepository userRepository,
                        AuditLogService auditLogService, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.appointmentRepository = appointmentRepository;
    }

    public List<AdminDoctorView> getPendingDoctors() {
        return doctorRepository.findByApprovalStatus(ApprovalStatus.PENDING).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AdminDoctorView> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public String reviewDoctor(Long doctorId, AdminReviewRequest request, Long adminId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        if (doctor.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "این درخواست قبلاً بررسی شده است");
        }

        if (Boolean.TRUE.equals(request.approve)) {
            doctor.setApprovalStatus(ApprovalStatus.APPROVED);
            doctor.setRejectionReason(null);
        } else {
            if (request.rejectionReason == null || request.rejectionReason.trim().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "دلیل رد الزامی است");
            }
            doctor.setApprovalStatus(ApprovalStatus.REJECTED);
            doctor.setRejectionReason(request.rejectionReason);
        }

        doctor.setReviewedBy(userRepository.getReferenceById(adminId));
        doctor.setReviewedAt(LocalDateTime.now());
        doctorRepository.save(doctor);

        auditLogService.log(adminId, null,
                Boolean.TRUE.equals(request.approve) ? AuditLogService.APPROVE_DOCTOR : AuditLogService.REJECT_DOCTOR,
                "doctor", doctor.getId(), null);

        return Boolean.TRUE.equals(request.approve) ? "پزشک تأیید شد" : "درخواست پزشک رد شد";
    }

    @Transactional
    public String deactivateDoctor(Long doctorId, String reason, Long adminId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        if (doctor.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "فقط پزشکان تأییدشده قابل غیرفعال‌سازی هستند");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "دلیل غیرفعال‌سازی الزامی است");
        }
        // B1-7: محدودیت طول دلیل غیرفعال‌سازی (بررسی دفاعی در سرویس)
        if (reason.length() > 250) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "دلیل غیرفعال‌سازی حداکثر ۲۵۰ کاراکتر است");
        }

        doctor.setApprovalStatus(ApprovalStatus.INACTIVE);
        doctor.setDeactivationReason(reason);
        doctorRepository.save(doctor);

        auditLogService.log(adminId, null, AuditLogService.DEACTIVATE_DOCTOR,
                "doctor", doctor.getId(), "reason=" + reason);

        return "پزشک با موفقیت غیرفعال شد";
    }

    /**
     * B2-2: تعداد نوبت‌های آینده‌ی RESERVED پزشک.
     * بعد از غیرفعال‌سازی، مدیر را از تعداد نوبت‌هایی که باید دستی بررسی شوند آگاه می‌کند.
     */
    @Transactional(readOnly = true)
    public long countUpcomingReservedAppointments(Long doctorId) {
        return appointmentRepository
                .findBySlotDoctorIdAndStatusAndSlotStartAtAfter(doctorId, AppointmentStatus.RESERVED, LocalDateTime.now())
                .size();
    }

    @Transactional
    public String activateDoctor(Long doctorId, Long adminId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        if (doctor.getApprovalStatus() != ApprovalStatus.INACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "فقط پزشکان غیرفعال قابل فعال‌سازی هستند");
        }

        doctor.setApprovalStatus(ApprovalStatus.APPROVED);
        doctor.setDeactivationReason(null);
        doctorRepository.save(doctor);

        auditLogService.log(adminId, null, AuditLogService.ACTIVATE_DOCTOR,
                "doctor", doctor.getId(), null);

        return "پزشک با موفقیت فعال شد";
    }

    private AdminDoctorView toDto(Doctor doctor) {
        return new AdminDoctorView(
                doctor.getId(),
                doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName(),
                doctor.getUser().getPhone(),
                doctor.getMedicalLicenseNo(),
                doctor.getSpecialty(),
                doctor.getClinicName(),
                doctor.getClinicAddress(),
                doctor.getExperienceYears(),
                doctor.getEducation(),
                doctor.getApprovalStatus(),
                doctor.getRejectionReason(),
                doctor.getDeactivationReason(),
                doctor.getReviewedAt(),
                doctor.getCreatedAt()
        );
    }
}
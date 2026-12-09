package com.example.demo.user.service;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.AdminDoctorView;
import com.example.demo.user.dto.AdminReviewRequest;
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

    public AdminService(DoctorRepository doctorRepository, UserRepository userRepository,
                        AuditLogService auditLogService) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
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

        // فقط پزشکان PENDING قابل بررسی هستند
        if (doctor.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "این درخواست قبلاً بررسی شده است");
        }

        if (request.approve) {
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
                request.approve ? AuditLogService.APPROVE_DOCTOR : AuditLogService.REJECT_DOCTOR,
                "doctor", doctor.getId(), null);

        return request.approve ? "پزشک تأیید شد" : "درخواست پزشک رد شد";
    }

    @Transactional
    public String toggleDoctorStatus(Long doctorId, Long adminId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        boolean reactivated = doctor.getApprovalStatus() == ApprovalStatus.INACTIVE;
        doctor.setApprovalStatus(reactivated ? ApprovalStatus.APPROVED : ApprovalStatus.INACTIVE);

        doctorRepository.save(doctor);

        auditLogService.log(adminId, null,
                reactivated ? AuditLogService.ACTIVATE_DOCTOR : AuditLogService.DEACTIVATE_DOCTOR,
                "doctor", doctor.getId(), null);
        return "وضعیت پزشک با موفقیت تغییر کرد";
    }

    private AdminDoctorView toDto(Doctor doctor) {
        return new AdminDoctorView(
                doctor.getId(),
                doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName(),
                doctor.getUser().getPhone(),
                doctor.getMedicalLicenseNo(),
                doctor.getSpecialty(),
                doctor.getClinicName(),
                doctor.getExperienceYears(),
                doctor.getEducation(),
                doctor.getApprovalStatus(),
                doctor.getRejectionReason(),
                doctor.getReviewedAt(),
                doctor.getCreatedAt()
        );
    }
}
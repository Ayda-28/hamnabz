package com.example.demo.user.service;

import com.example.demo.common.BusinessException;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.AdminReviewRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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

    public List<Doctor> getPendingDoctors() {
        return doctorRepository.findByApprovalStatus(ApprovalStatus.PENDING);
    }

    @Transactional
    public String reviewDoctor(Long doctorId, AdminReviewRequest request, Long adminId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        if (request.approve) {
            doctor.setApprovalStatus(ApprovalStatus.APPROVED);
            doctor.setRejectionReason(null);
        } else {
            doctor.setApprovalStatus(ApprovalStatus.REJECTED);
            doctor.setRejectionReason(request.rejectionReason);
        }

        doctor.setReviewedBy(userRepository.getReferenceById(adminId));
        doctor.setReviewedAt(LocalDateTime.now());
        doctorRepository.save(doctor);

        // FR-47: تأیید یا رد پزشک
        auditLogService.log(adminId, null,
                request.approve ? AuditLogService.APPROVE_DOCTOR : AuditLogService.REJECT_DOCTOR,
                "doctor", doctor.getId(), null);

        return request.approve ? "پزشک تأیید شد" : "درخواست پزشک رد شد";
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Transactional
    public String toggleDoctorStatus(Long doctorId, Long adminId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        boolean reactivated = doctor.getApprovalStatus() == ApprovalStatus.INACTIVE;
        doctor.setApprovalStatus(reactivated ? ApprovalStatus.APPROVED : ApprovalStatus.INACTIVE);

        doctorRepository.save(doctor);

        // FR-47: غیرفعال‌سازی (یا فعال‌سازی دوباره) پزشک
        auditLogService.log(adminId, null,
                reactivated ? AuditLogService.ACTIVATE_DOCTOR : AuditLogService.DEACTIVATE_DOCTOR,
                "doctor", doctor.getId(), null);
        return "وضعیت پزشک با موفقیت تغییر کرد";
    }
}
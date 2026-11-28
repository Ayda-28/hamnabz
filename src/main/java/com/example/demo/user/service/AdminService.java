package com.example.demo.user.service;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.AdminReviewRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public AdminService(DoctorRepository doctorRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    public List<Doctor> getPendingDoctors() {
        return doctorRepository.findByApprovalStatus(ApprovalStatus.PENDING);
    }

    @Transactional
    public String reviewDoctor(Long doctorId, AdminReviewRequest request, Long adminId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));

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

        return request.approve ? "پزشک تأیید شد" : "درخواست پزشک رد شد";
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Transactional
    public String toggleDoctorStatus(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("پزشک یافت نشد"));

        if (doctor.getApprovalStatus() == ApprovalStatus.INACTIVE) {
            doctor.setApprovalStatus(ApprovalStatus.APPROVED);
        } else {
            doctor.setApprovalStatus(ApprovalStatus.INACTIVE);
        }

        doctorRepository.save(doctor);
        return "وضعیت پزشک با موفقیت تغییر کرد";
    }
}
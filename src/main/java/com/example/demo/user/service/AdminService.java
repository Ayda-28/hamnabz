/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.service;

/**
 *
 * @author Parand
 */
import com.example.demo.user.dto.AdminReviewRequest;
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.enums.ApprovalStatus;
import com.example.demo.user.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final DoctorRepository doctorRepository;

    public AdminService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> getPendingDoctors() {
        return doctorRepository.findByApprovalStatus(ApprovalStatus.PENDING);
    }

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
        
        doctor.setReviewedBy(adminId);
        doctor.setReviewedAt(LocalDateTime.now());
        doctorRepository.save(doctor);

        return request.approve ? "پزشک تأیید شد" : "درخواست پزشک رد شد";
    }

    // --- متدهای جدید اضافه شده ---
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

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
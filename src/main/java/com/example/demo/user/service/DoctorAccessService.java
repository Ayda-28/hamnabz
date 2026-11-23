/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.service;

/**
 *
 * @author Parand
 */
import com.example.demo.user.entity.DoctorAccess;
import com.example.demo.user.repository.DoctorAccessRepository;
import org.springframework.stereotype.Service;

@Service
public class DoctorAccessService {

    private final DoctorAccessRepository doctorAccessRepository;

    public DoctorAccessService(DoctorAccessRepository doctorAccessRepository) {
        this.doctorAccessRepository = doctorAccessRepository;
    }

    /**
     * بررسی می‌کند که آیا پزشک به پرونده بیمار دسترسی دارد یا خیر.
     * @param doctorId آیدی پروفایل پزشک
     * @param patientId آیدی پروفایل بیمار
     * @return true اگر دسترسی فعال باشد
     */
    public boolean isRelatedPatient(Long doctorId, Long patientId) {
        return doctorAccessRepository.findByPatientIdAndDoctorId(patientId, doctorId)
                .map(access -> access.getRevokedAt() == null) // اگر تاریخ لغو null باشد یعنی دسترسی فعال است
                .orElse(false); // اگر رکوردی نبود، یعنی دسترسی وجود ندارد
    }

    /**
     * دادن دسترسی به پزشک (برای استفاده در آینده توسط نگار)
     */
    public void grantAccess(Long doctorId, Long patientId) {
        DoctorAccess access = doctorAccessRepository.findByPatientIdAndDoctorId(patientId, doctorId)
                .orElse(new DoctorAccess());
        
        // اینجا باید پروفایل‌ها را ست کنیم (در مرحله بعد کامل می‌کنیم)
        // access.setDoctor(doctorProfile);
        // access.setPatient(patientProfile);
        access.setRevokedAt(null); // فعال کردن دسترسی
        
        doctorAccessRepository.save(access);
    }
}
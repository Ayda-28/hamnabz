/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.service;

/**
 *
 * @author Parand
 */
import com.example.demo.user.dto.DoctorRegisterRequest;
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.entity.User;
import com.example.demo.user.enums.ApprovalStatus;
import com.example.demo.user.enums.Role;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(UserRepository userRepository, DoctorRepository doctorRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerDoctor(DoctorRegisterRequest request) {
        if (request.phone != null && userRepository.existsByPhone(request.phone)) {
            throw new RuntimeException("شماره موبایل تکراری است");
        }
        if (request.username != null && userRepository.existsByUsername(request.username)) {
            throw new RuntimeException("نام کاربری تکراری است");
        }
        // چک کردن تکراری نبودن شماره نظام پزشکی
        boolean licenseExists = doctorRepository.findAll().stream()
                .anyMatch(d -> d.getMedicalLicenseNo() != null && d.getMedicalLicenseNo().equals(request.medicalLicenseNo));
        if (licenseExists) {
            throw new RuntimeException("شماره نظام پزشکی تکراری است");
        }

        User user = new User();
        user.setUsername(request.username);
        user.setFirstName(request.firstName);
        user.setLastName(request.lastName);
        user.setPhone(request.phone);
        user.setPassword(passwordEncoder.encode(request.password));
        user.setRole(Role.DOCTOR);
        user.setActive(true);
        user = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setMedicalLicenseNo(request.medicalLicenseNo);
        doctor.setSpecialty(request.specialty);
        doctor.setClinicName(request.clinicName);
        doctor.setClinicAddress(request.clinicAddress);
        doctor.setExperienceYears(request.experienceYears);
        doctor.setEducation(request.education);
        doctor.setApprovalStatus(ApprovalStatus.PENDING);
        doctorRepository.save(doctor);

        return "درخواست عضویت پزشک ثبت شد و در انتظار تأیید مدیر است.";
    }

    public List<Doctor> getApprovedDoctors() {
        return doctorRepository.findByApprovalStatus(ApprovalStatus.APPROVED);
    }
}
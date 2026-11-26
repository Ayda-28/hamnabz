/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.service;

/**
 *
 * @author Parand
 */
import com.example.demo.security.JwtService;
import com.example.demo.user.dto.LoginRequest;
import com.example.demo.user.dto.LoginResponse;
import com.example.demo.user.dto.RegisterRequest;
import com.example.demo.user.entity.Doctor;
import com.example.demo.user.entity.Patient;
import com.example.demo.user.entity.Secretary;
import com.example.demo.user.entity.User;
import com.example.demo.user.enums.Role;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.SecretaryRepository;
import com.example.demo.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final SecretaryRepository secretaryRepository;
    private final ConsentService consentService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, 
                       PatientRepository patientRepository,
                       DoctorRepository doctorRepository, 
                       SecretaryRepository secretaryRepository,
                       ConsentService consentService,
                       PasswordEncoder passwordEncoder, 
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.secretaryRepository = secretaryRepository;
        this.consentService = consentService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public String registerPatient(RegisterRequest request) {
        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("شماره موبایل تکراری است");
        }
        if (request.getNationalCode() != null && patientRepository.existsByNationalCode(request.getNationalCode())) {
            throw new RuntimeException("کد ملی تکراری است");
        }

        User user = new User();
        user.setPhone(request.getPhone());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.PATIENT);
        user.setActive(true);
        user = userRepository.save(user);

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setNationalCode(request.getNationalCode());
        patient = patientRepository.save(patient);
        consentService.accept(patient.getId());

        return "ثبت‌نام بیمار با موفقیت انجام شد";
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .or(() -> userRepository.findByPhone(request.getUsername()))
                .or(() -> patientRepository.findByNationalCode(request.getUsername()).map(Patient::getUser))
                .orElseThrow(() -> new RuntimeException("نام کاربری یا رمز عبور اشتباه است"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("نام کاربری یا رمز عبور اشتباه است");
        }

        // بررسی فعال بودن و حذف نشدن
        if (!user.isActive() || user.getDeletedAt() != null) {
            throw new RuntimeException("حساب کاربری شما غیرفعال یا حذف شده است");
        }

        org.springframework.security.core.userdetails.User userDetails =
            new org.springframework.security.core.userdetails.User(
                user.getId().toString(), user.getPassword(), java.util.Collections.emptyList());

        String token = jwtService.generateToken(user.getId(), userDetails);

        Long profileId = null;
        Long doctorId = null;
        String approvalStatus = null;
        String rejectionReason = null;

        // پیدا کردن آیدی پروفایل بر اساس نقش
        if (user.getRole() == Role.PATIENT) {
            profileId = patientRepository.findByUserId(user.getId()).map(Patient::getId).orElse(null);
        } else if (user.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUserId(user.getId()).orElse(null);
            if (doctor != null) {
                doctorId = doctor.getId();
                profileId = doctor.getId();
                approvalStatus = doctor.getApprovalStatus().name();
                rejectionReason = doctor.getRejectionReason();
                
                if ("INACTIVE".equals(approvalStatus)) {
                    throw new RuntimeException("حساب پزشکی شما توسط مدیر غیرفعال شده است");
                }
            }
        } else if (user.getRole() == Role.SECRETARY) { // <--- اضافه شد
            Secretary secretary = secretaryRepository.findByUserId(user.getId()).orElse(null);
            if (secretary != null) {
                doctorId = secretary.getDoctor().getId(); // پیدا کردن پزشک مربوطه
            }
        }

        return new LoginResponse(token, user.getRole().name(), user.getId(), profileId, doctorId,
                                 approvalStatus, rejectionReason);
    }
}
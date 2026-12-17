package com.example.demo.user.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.User;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.user.RoleName;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.dto.DoctorRegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /** پروفایل پزشک بر اساس users.id؛ اگر نباشد ۴۰۴. */
    public Doctor getByUserId(Long userId) {
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));
    }

    @Transactional
    public Doctor updateProfile(Long userId, DoctorProfileUpdateRequest request) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        doctor.getUser().setFirstName(request.getFirstName());
        doctor.getUser().setLastName(request.getLastName());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setClinicName(request.getClinicName());
        doctor.setClinicAddress(request.getClinicAddress());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setEducation(request.getEducation());

        userRepository.save(doctor.getUser());
        return doctorRepository.save(doctor);
    }

    /**
     * B1-7: اعتبارسنجی ورودی به Bean Validation منتقل شد (روی DoctorRegisterRequest).
     * اینجا فقط بررسی‌های یکتایی انجام می‌شود.
     */
    @Transactional
    public String registerDoctor(DoctorRegisterRequest request) {
        if (userRepository.existsByPhone(request.phone)) {
            throw new BusinessException(HttpStatus.CONFLICT, "شماره موبایل تکراری است");
        }
        if (userRepository.existsByUsername(request.username)) {
            throw new BusinessException(HttpStatus.CONFLICT, "نام کاربری تکراری است");
        }
        if (doctorRepository.existsByMedicalLicenseNo(request.medicalLicenseNo)) {
            throw new BusinessException(HttpStatus.CONFLICT, "شماره نظام پزشکی تکراری است");
        }

        User user = new User();
        user.setUsername(request.username);
        user.setFirstName(request.firstName);
        user.setLastName(request.lastName);
        user.setPhone(request.phone);
        user.setPasswordHash(passwordEncoder.encode(request.password));
        user.setRole(RoleName.DOCTOR);
        user.setActive(true);
        user = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setMedicalLicenseNo(request.medicalLicenseNo);
        doctor.setSpecialty(request.specialty);
        doctor.setClinicName(request.clinicName);
        doctor.setClinicAddress(request.clinicAddress);
        if (request.city != null && !request.city.isBlank()) {
            doctor.setCity(request.city.trim());
        }
        doctor.setExperienceYears(request.experienceYears.shortValue());
        doctor.setEducation(request.education);
        doctor.setApprovalStatus(ApprovalStatus.PENDING);
        doctorRepository.save(doctor);

        return "درخواست عضویت پزشک ثبت شد و در انتظار تأیید مدیر است.";
    }

    public List<Doctor> getApprovedDoctors() {
        return doctorRepository.findByApprovalStatus(ApprovalStatus.APPROVED);
    }

    public Page<Doctor> searchApproved(String query, String city, Pageable pageable) {
        return doctorRepository.searchApproved(query, city, pageable);
    }
}
package com.example.demo.user.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import com.example.demo.common.BusinessException;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.entity.enums.RoleName;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.dto.DoctorRegisterRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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

    @Transactional
    public String registerDoctor(DoctorRegisterRequest request) {
        if (blank(request.username) || blank(request.password) || blank(request.firstName)
                || blank(request.lastName) || blank(request.phone)
                || blank(request.medicalLicenseNo) || blank(request.specialty)
                || blank(request.clinicName) || blank(request.clinicAddress)
                || blank(request.education) || request.experienceYears == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "فیلدهای الزامی را کامل کنید");
        }
        if (!request.medicalLicenseNo.matches("\\d{5}")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "شماره نظام پزشکی باید ۵ رقم عددی باشد");
        }
        if (request.experienceYears < 0 || request.experienceYears > 80) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "سال‌های تجربه معتبر نیست");
        }
        if (request.password.length() < 8) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "رمز عبور باید حداقل ۸ کاراکتر باشد");
        }
        if (!request.phone.matches("^09\\d{9}$")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "فرمت شماره موبایل صحیح نیست");
        }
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

    private boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public List<Doctor> getApprovedDoctors() {
        return doctorRepository.findByApprovalStatus(ApprovalStatus.APPROVED);
    }

    public Page<Doctor> searchApproved(String query, String city, Pageable pageable) {
        return doctorRepository.searchApproved(query, city, pageable);
    }
}
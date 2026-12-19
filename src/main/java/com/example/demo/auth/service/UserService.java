package com.example.demo.auth.service;

import com.example.demo.record.service.ConsentService;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.user.domain.Secretary;
import com.example.demo.user.User;
import com.example.demo.user.RoleName;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.SecretaryRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.auth.security.JwtService;
import com.example.demo.auth.dto.LoginRequest;
import com.example.demo.auth.dto.LoginResponse;
import com.example.demo.user.dto.RegisterRequest;
import org.springframework.http.HttpStatus;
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
        // اعتبارسنجی کنترلر (@AssertTrue) این را هم می‌گیرد؛ این بررسی برای فراخوانی مستقیم سرویس است
        // و تضمین می‌کند بدون رضایت هیچ کاربر یا ردیف consents ساخته نشود.
        if (!request.isConsentAccepted()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "پذیرش رضایت‌نامه الزامی است");
        }
        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw new BusinessException(HttpStatus.CONFLICT, "شماره موبایل تکراری است");
        }
        if (request.getNationalCode() != null && patientRepository.existsByNationalCode(request.getNationalCode())) {
            throw new BusinessException(HttpStatus.CONFLICT, "کد ملی تکراری است");
        }

        User user = new User();
        user.setPhone(request.getPhone());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(RoleName.PATIENT);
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
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "نام کاربری یا رمز عبور اشتباه است"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "نام کاربری یا رمز عبور اشتباه است");
        }

        if (!user.isActive() || user.getDeletedAt() != null) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "حساب کاربری شما غیرفعال یا حذف شده است");
        }

        org.springframework.security.core.userdetails.User userDetails =
                new org.springframework.security.core.userdetails.User(
                        user.getId().toString(), user.getPasswordHash(), java.util.Collections.emptyList());

        String token = jwtService.generateToken(user.getId(), userDetails);

        Long profileId = null;
        Long doctorId = null;
        String approvalStatus = null;
        String rejectionReason = null;

        if (user.getRole() == RoleName.PATIENT) {
            profileId = patientRepository.findByUserId(user.getId()).map(Patient::getId).orElse(null);
        } else if (user.getRole() == RoleName.DOCTOR) {
            Doctor doctor = doctorRepository.findByUserId(user.getId()).orElse(null);
            if (doctor != null) {
                doctorId = doctor.getId();
                profileId = doctor.getId();
                approvalStatus = doctor.getApprovalStatus().name();
                rejectionReason = doctor.getRejectionReason();

                if ("INACTIVE".equals(approvalStatus)) {
                    throw new BusinessException(HttpStatus.UNAUTHORIZED, "حساب پزشکی شما توسط مدیر غیرفعال شده است");
                }
            }
        } else if (user.getRole() == RoleName.SECRETARY) {
            Secretary secretary = secretaryRepository.findByUserId(user.getId()).orElse(null);
            if (secretary != null) {
                doctorId = secretary.getDoctor().getId();
            }
        }

        // B1-3: ساخت نام کامل برای نمایش در پنل‌ها
        String fullName = (user.getFirstName() != null ? user.getFirstName() : "") + " " + 
                          (user.getLastName() != null ? user.getLastName() : "");
        fullName = fullName.trim();
        if (fullName.isEmpty()) {
            fullName = user.getUsername() != null ? user.getUsername() : "کاربر";
        }

        return new LoginResponse(token, user.getRole().name(), user.getId(), profileId, doctorId,
                approvalStatus, rejectionReason, fullName);
    }
}
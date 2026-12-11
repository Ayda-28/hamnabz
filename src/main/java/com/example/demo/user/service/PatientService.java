package com.example.demo.user.service;

import com.example.demo.common.BusinessException;
import com.example.demo.entity.Patient;
import com.example.demo.entity.User;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.PatientProfileRequest;
import com.example.demo.user.dto.PatientProfileResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientService(PatientRepository patientRepository, UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PatientProfileResponse updateProfile(Long userId, PatientProfileRequest request) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));

        User user = patient.getUser();

        // بررسی تکراری نبودن کد ملی
        if (!patient.getNationalCode().equals(request.getNationalCode())) {
            if (patientRepository.existsByNationalCode(request.getNationalCode())) {
                throw new BusinessException(HttpStatus.CONFLICT, "کد ملی وارد شده متعلق به بیمار دیگری است");
            }
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        patient.setNationalCode(request.getNationalCode());

        userRepository.save(user);
        patientRepository.save(patient);

        return new PatientProfileResponse(
                patient.getId(),
                user.getFirstName(),
                user.getLastName(),
                patient.getNationalCode(),
                user.getPhone()
        );
    }

    public PatientProfileResponse getProfile(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));
        User user = patient.getUser();
        return new PatientProfileResponse(
                patient.getId(),
                user.getFirstName(),
                user.getLastName(),
                patient.getNationalCode(),
                user.getPhone()
        );
    }
}
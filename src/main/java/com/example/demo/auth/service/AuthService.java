package com.example.demo.auth.service;

import com.example.demo.auth.dto.AuthMeResponse;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.SecretaryRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.user.RoleName;
import com.example.demo.user.User;
import com.example.demo.user.domain.Doctor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** وضعیت نشست کاربر واردشده. */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final SecretaryRepository secretaryRepository;

    public AuthService(UserRepository userRepository,
                       DoctorRepository doctorRepository,
                       SecretaryRepository secretaryRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.secretaryRepository = secretaryRepository;
    }

    /** نقش، نام کامل و شناسه‌ی پزشک (برای پزشک و منشی). کاربر ناموجود ۴۰۱ می‌گیرد. */
    public AuthMeResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "کاربر یافت نشد"));

        String fullName = (user.getFirstName() != null ? user.getFirstName() : "") + " " +
                (user.getLastName() != null ? user.getLastName() : "");
        fullName = fullName.trim();
        if (fullName.isEmpty()) {
            fullName = user.getUsername() != null ? user.getUsername() : "کاربر";
        }

        Long doctorId = null;
        if (user.getRole() == RoleName.DOCTOR) {
            doctorId = doctorRepository.findByUserId(userId).map(Doctor::getId).orElse(null);
        } else if (user.getRole() == RoleName.SECRETARY) {
            doctorId = secretaryRepository.findByUserId(userId)
                    .map(sec -> sec.getDoctor() != null ? sec.getDoctor().getId() : null).orElse(null);
        }

        return new AuthMeResponse(user.getId(), user.getRole().name(), fullName, doctorId);
    }
}

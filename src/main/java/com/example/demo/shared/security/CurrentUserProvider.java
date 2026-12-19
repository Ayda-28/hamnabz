package com.example.demo.shared.security;

import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Secretary;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.SecretaryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * کاربر واردشده را از توکن JWT می‌خواند (subject توکن همان users.id است؛ مثل بقیه‌ی کنترلرها)
 * و شناسه‌ی پروفایل بیمار / پزشک / پزشکِ منشی را برمی‌گرداند.
 */
@Component
public class CurrentUserProvider {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final SecretaryRepository secretaryRepository;

    public CurrentUserProvider(PatientRepository patientRepository,
                               DoctorRepository doctorRepository,
                               SecretaryRepository secretaryRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.secretaryRepository = secretaryRepository;
    }

    /** شناسه‌ی کاربر (users.id). */
    public Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "ابتدا وارد شوید");
        }
        try {
            return Long.valueOf(auth.getName());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "توکن نامعتبر است");
        }
    }

    /** شناسه‌ی ردیف جدول patients؛ اگر کاربر بیمار نباشد ۴۰۳. */
    public Long currentPatientId() {
        return patientRepository.findByUserId(currentUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "این بخش مخصوص بیماران است"))
                .getId();
    }

    /** شناسه‌ی ردیف جدول doctors؛ اگر کاربر پزشکِ تأییدشده نباشد ۴۰۳. */
    public Long currentDoctorId() {
        Doctor doctor = doctorRepository.findByUserId(currentUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "این بخش مخصوص پزشکان است"));
        requireApproved(doctor);
        return doctor.getId();
    }

    /** شناسه‌ی پزشکی که منشیِ واردشده به او وصل است؛ اگر کاربر منشی نباشد ۴۰۳. */
    public Long currentSecretaryDoctorId() {
        Secretary secretary = secretaryRepository.findByUserId(currentUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "این بخش مخصوص منشی‌ها است"));
        Doctor doctor = doctorRepository.findById(secretary.getDoctor().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "پزشک مرتبط یافت نشد"));
        requireApproved(doctor);
        return doctor.getId();
    }

    /**
     * شناسه‌ی پزشکی که کاربر واردشده از طرف او کار می‌کند: خودِ پزشک، یا پزشکِ منشی.
     * در هر دو حالت پزشک باید تأییدشده باشد، وگرنه ۴۰۳.
     */
    public Long currentStaffDoctorId() {
        Long userId = currentUserId();

        Doctor doctor = doctorRepository.findByUserId(userId).orElse(null);
        if (doctor != null) {
            requireApproved(doctor);
            return doctor.getId();
        }

        Secretary secretary = secretaryRepository.findByUserId(userId).orElse(null);
        if (secretary != null && secretary.getDoctor() != null) {
            Doctor secretaryDoctor = doctorRepository.findById(secretary.getDoctor().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "پزشک مرتبط یافت نشد"));
            requireApproved(secretaryDoctor);
            return secretaryDoctor.getId();
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "شما به پنل پزشک دسترسی ندارید");
    }

    private void requireApproved(Doctor doctor) {
        if (doctor.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "حساب پزشک هنوز تأیید نشده است");
        }
    }
}

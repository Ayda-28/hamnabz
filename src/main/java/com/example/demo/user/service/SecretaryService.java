package com.example.demo.user.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.user.domain.Secretary;
import com.example.demo.user.User;
import com.example.demo.user.RoleName;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.SecretaryRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.user.dto.SecretaryCreateRequest;
import com.example.demo.user.dto.SecretaryView;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SecretaryService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final SecretaryRepository secretaryRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public SecretaryService(UserRepository userRepository,
                            DoctorRepository doctorRepository,
                            SecretaryRepository secretaryRepository,
                            PasswordEncoder passwordEncoder,
                            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.secretaryRepository = secretaryRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public SecretaryView createSecretary(Long doctorUserId, Long actorUserId, SecretaryCreateRequest request) {
        // 1. بررسی تکراری نبودن نام کاربری
        if (userRepository.existsByUsername(request.username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "نام کاربری تکراری است");
        }

        // 2. پیدا کردن پزشک
        Doctor doctor = doctorRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "پزشک یافت نشد"));
        if (doctor.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "حساب پزشک هنوز تأیید نشده است");
        }

        // 3. ساخت کاربر جدید با نقش منشی
        User user = new User();
        user.setUsername(request.username);
        user.setFirstName(request.firstName);
        user.setLastName(request.lastName);
        user.setPasswordHash(passwordEncoder.encode(request.password));
        user.setRole(RoleName.SECRETARY);
        user.setActive(true);
        user = userRepository.save(user);

        // 4. ساخت منشی و اتصال به پزشک
        Secretary secretary = new Secretary();
        secretary.setUser(user);
        secretary.setDoctor(doctor);
        secretary = secretaryRepository.save(secretary);

        // 5. ثبت لاگ
        auditLogService.log(actorUserId, null, "CREATE_SECRETARY", "secretary", secretary.getId(),
                "doctorId=" + doctor.getId());

        return SecretaryView.from(secretary);
    }

    @Transactional(readOnly = true)
    public List<SecretaryView> getSecretariesForDoctor(Long doctorId) {
        return secretaryRepository.findByDoctorId(doctorId).stream()
                .map(SecretaryView::from)
                .collect(Collectors.toList());
    }

    /**
     * فعال یا غیرفعال کردن حساب منشی توسط پزشک مالک (B3-5).
     * پیوند منشی با پزشک حفظ می‌شود؛ فقط user.active تغییر می‌کند و ورود و توکن منشی رد می‌شود.
     */
    @Transactional
    public void setSecretaryActive(Long secretaryId, Long doctorId, Long actorUserId, boolean active) {
        Secretary secretary = secretaryRepository.findById(secretaryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "منشی یافت نشد"));

        // بررسی مالکیت: فقط پزشک متصل به این منشی می‌تواند وضعیت او را تغییر دهد
        if (!secretary.getDoctor().getId().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "شما مجاز به تغییر وضعیت این منشی نیستید");
        }

        User user = secretary.getUser();
        if (user.isActive() == active) {
            return; // وضعیت از قبل همین است؛ تغییری لازم نیست
        }

        user.setActive(active);
        userRepository.save(user);

        auditLogService.log(actorUserId, null,
                active ? "ACTIVATE_SECRETARY" : "DEACTIVATE_SECRETARY",
                "secretary", secretaryId, "doctorId=" + doctorId);
    }
}
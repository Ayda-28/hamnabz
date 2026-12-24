package com.example.demo.appointment.service;

import com.example.demo.appointment.config.AppointmentRules;
import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.dto.StaffBookRequest;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Patient;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.user.User;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.schedule.repository.DoctorLeaveRepository;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.notification.service.NotificationService;
import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    /** پیام یکسان برای «کد ملی ناشناخته» و «موبایل ناهماهنگ» تا وجود بیماران فاش نشود. */
    private static final String PATIENT_NOT_FOUND =
            "بیماری با این مشخصات یافت نشد. بیمار باید ابتدا در سامانه ثبت‌نام کند.";

    /** پیام یکسان برای رزرو هم‌زمان (دفاع در برابر تداخل unique constraint). */
    private static final String CONCURRENT_BOOKING =
            "این زمان همین الان توسط فرد دیگری رزرو شد. زمان دیگری انتخاب کنید.";

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AppointmentRules rules;
    private final DoctorLeaveRepository doctorLeaveRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              TimeSlotRepository timeSlotRepository,
                              PatientRepository patientRepository,
                              UserRepository userRepository,
                              NotificationService notificationService,
                              AppointmentRules rules,
                              DoctorLeaveRepository doctorLeaveRepository) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.rules = rules;
        this.doctorLeaveRepository = doctorLeaveRepository;
    }

    // رزرو توسط خود بیمار

    @Transactional
    public String bookAppointment(Long userId, Long slotId) {
        TimeSlot slot = lockSlot(slotId);
        requireBookable(slot);

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));
        User bookedBy = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "کاربر یافت نشد"));

        try {
            reserve(patient, slot, bookedBy,
                    "شما در همین روز نوبت دیگری با فاصله کمتر از یک ساعت دارید.");
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(HttpStatus.CONFLICT, CONCURRENT_BOOKING);
        }

        notificationService.createNotification(userId, "نوبت شما با موفقیت رزرو شد.");
        notificationService.createNotification(slot.getDoctor().getUser().getId(),
                "یک نوبت جدید برای شما ثبت شد.");
        return "نوبت با موفقیت رزرو شد";
    }

    // ثبت توسط پزشک یا منشی (FR-28)

    @Transactional
    public AppointmentView bookByStaff(Long staffUserId, Long staffDoctorId, StaffBookRequest request) {
        TimeSlot slot = lockSlot(request.slotId());
        if (!slot.getDoctor().getId().equals(staffDoctorId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "این زمان متعلق به پزشک شما نیست");
        }
        Patient patient = findRegisteredPatient(request.nationalCode(), request.phone());
        requireBookable(slot);

        User staff = userRepository.findById(staffUserId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "کاربر یافت نشد"));

        Appointment appointment;
        try {
            appointment = reserve(patient, slot, staff,
                    "این بیمار در همین روز نوبت دیگری با فاصله کمتر از یک ساعت دارد");
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(HttpStatus.CONFLICT, CONCURRENT_BOOKING);
        }

        notificationService.createNotification(patient.getUser(), appointment,
                "APPOINTMENT_CREATED", "نوبت شما توسط مرکز ثبت شد.");
        User doctorUser = slot.getDoctor().getUser();
        if (!doctorUser.getId().equals(staffUserId)) {
            notificationService.createNotification(doctorUser, appointment,
                    "APPOINTMENT_CREATED", "یک نوبت جدید توسط منشی برای شما ثبت شد.");
        }
        return AppointmentView.from(appointment);
    }

    // کمکی

    /** زمان را با قفل ردیف می‌گیرد تا دو رزرو هم‌زمان یک زمان را نگیرند. */
    private TimeSlot lockSlot(Long slotId) {
        return timeSlotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "زمان یافت نشد"));
    }

    /**
     * قابلیت رزرو را چک می‌کند: وضعیت زمان، گذشته نبودن، مرخصی نبودن و تأیید شدن پزشک.
     * (NFR-22: رزرو فقط با پزشک تأییدشده)
     */
    private void requireBookable(TimeSlot slot) {
        requireApprovedDoctor(slot);
        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "این زمان قبلاً رزرو شده یا مسدود است");
        }
        if (slot.getStartAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(HttpStatus.CONFLICT, "این زمان گذشته است");
        }
        if (doctorLeaveRepository.isOnLeave(slot)) {
            throw new BusinessException(HttpStatus.CONFLICT, "پزشک در این تاریخ مرخصی است");
        }
    }

    /**
     * NFR-22: رزرو فقط با پزشک تأییدشده (APPROVED).
     * اگر پزشک PENDING، REJECTED یا INACTIVE باشد، ۴۰۹ با پیام «پزشک فعال نیست» برمی‌گردد.
     */
    private void requireApprovedDoctor(TimeSlot slot) {
        var doctor = slot.getDoctor();
        if (doctor == null || doctor.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BusinessException(HttpStatus.CONFLICT, "پزشک فعال نیست");
        }
    }

    private Patient findRegisteredPatient(String nationalCode, String phone) {
        Patient patient = patientRepository.findByNationalCode(nationalCode)
                .filter(p -> phone.equals(p.getUser().getPhone()))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, PATIENT_NOT_FOUND));
        User user = patient.getUser();
        if (!user.isActive() || user.getDeletedAt() != null) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "حساب این بیمار غیرفعال است و نمی‌توان برایش نوبت ثبت کرد");
        }
        return patient;
    }

    /** قانون تداخل را بررسی می‌کند، نوبت را می‌سازد و زمان را «رزروشده» می‌کند. */
    private Appointment reserve(Patient patient, TimeSlot slot, User bookedBy, String clashMessage) {
        // قفل بیمار (بعد از قفل زمان، همیشه به همین ترتیب): درخواست‌های هم‌زمان یک بیمار پشت هم اجرا می‌شوند
        patientRepository.findByIdForUpdate(patient.getId());
        for (Appointment existing : appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(patient.getId())) {
            if (existing.getStatus() != AppointmentStatus.RESERVED) {
                continue;
            }
            LocalDateTime other = existing.getSlot().getStartAt();
            boolean sameDay = other.toLocalDate().equals(slot.getStartAt().toLocalDate());
            if (sameDay && Math.abs(Duration.between(other, slot.getStartAt()).toMinutes()) < rules.getPatientConflictMinutes()) {
                throw new BusinessException(HttpStatus.CONFLICT, clashMessage);
            }
        }
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setSlot(slot);
        appointment.setBookedBy(bookedBy);
        appointment.setStatus(AppointmentStatus.RESERVED);
        slot.setStatus(SlotStatus.BOOKED);
        timeSlotRepository.save(slot);
        appointmentRepository.save(appointment);
        return appointment;
    }
}
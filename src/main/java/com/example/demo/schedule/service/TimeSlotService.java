package com.example.demo.schedule.service;

import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.schedule.domain.DoctorLeave;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.user.User;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.schedule.repository.DoctorLeaveRepository;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.schedule.dto.LeaveResponse;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.audit.service.AuditLogService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorLeaveRepository doctorLeaveRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final AppointmentRepository appointmentRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository,
                           DoctorRepository doctorRepository,
                           DoctorLeaveRepository doctorLeaveRepository,
                           UserRepository userRepository,
                           AuditLogService auditLogService,
                           AppointmentRepository appointmentRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.doctorRepository = doctorRepository;
        this.doctorLeaveRepository = doctorLeaveRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * برای هر تاریخ درخواست، بازهٔ [شروع، پایان] را به نوبت‌های هم‌اندازه تقسیم می‌کند.
     * <ul>
     *   <li>روزی که با مرخصی پزشک تداخل دارد رد می‌شود.</li>
     *   <li>اگر سقف ظرفیت روزانه تعیین شده باشد، نوبت‌های قبلیِ همان روز هم در سقف حساب می‌شوند.</li>
     *   <li>زمانی که قبلاً برای همان پزشک ساخته شده دوباره ساخته نمی‌شود، پس فراخوانی تکراری بی‌خطر است.</li>
     * </ul>
     * @return فقط نوبت‌های تازه‌ساخته‌شده
     */
    @Transactional
    public List<TimeSlot> generateSlots(Long doctorId, Long actorUserId, TimeSlotGenerateRequest request) {
        // @Min روی DTO فقط در ورودی کنترلر (@Valid) اعمال می‌شود. این بررسی برای فراخوانی مستقیم سرویس
        // لازم است، چون با مدت صفر یا منفی حلقه‌ی ساخت زمان‌ها درست تمام نمی‌شود.
        //noinspection ConstantValue
        if (request.durationMinutes <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "مدت زمان هر نوبت باید بزرگتر از صفر باشد");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        List<TimeSlot> createdSlots = new ArrayList<>();

        for (LocalDate date : request.dates) {
            long leaves = doctorLeaveRepository.countOverlapping(
                    doctorId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());

            if (leaves > 0) {
                continue;
            }

            // ظرفیت روزانه: نوبت‌های قبلی همان روز هم در سقف حساب می‌شوند
            boolean hasCapacityLimit = request.maxDailyCapacity != null && request.maxDailyCapacity > 0;
            long daySlotCount = hasCapacityLimit
                    ? timeSlotRepository.countByDoctorIdAndStartAtBetween(
                    doctorId, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                    : 0;

            // مقایسه با تاریخ و ساعت انجام می‌شود، چون LocalTime بعد از نیمه‌شب به ۰۰:۰۰ برمی‌گردد
            LocalDateTime slotStartAt = date.atTime(request.startTime);
            LocalDateTime dayEndAt = date.atTime(request.endTime);
            while (!slotStartAt.plusMinutes(request.durationMinutes).isAfter(dayEndAt)) {
                if (hasCapacityLimit && daySlotCount >= request.maxDailyCapacity) {
                    break;
                }

                if (!timeSlotRepository.existsByDoctorIdAndStartAt(doctorId, slotStartAt)) {
                    TimeSlot slot = new TimeSlot();
                    slot.setDoctor(doctor);
                    slot.setStartAt(slotStartAt);
                    slot.setEndAt(slotStartAt.plusMinutes(request.durationMinutes));
                    slot.setStatus(SlotStatus.AVAILABLE);
                    createdSlots.add(timeSlotRepository.save(slot));
                    daySlotCount++;
                }

                slotStartAt = slotStartAt.plusMinutes(request.durationMinutes);
            }
        }

        if (!createdSlots.isEmpty()) {
            auditLogService.log(actorUserId, null, AuditLogService.GENERATE_SLOTS, "doctor", doctorId,
                    "slots=" + createdSlots.size());
        }
        return createdSlots;
    }

    /**
     * مرخصی پزشک را برای بازهٔ [startDate, endDate] (هر دو روز شامل) ثبت می‌کند و
     * زمان‌های آزاد آن بازه را «مسدود» می‌کند تا قابل رزرو نباشند.
     * نوبت‌هایی که قبلاً رزرو شده‌اند دست‌نخورده می‌مانند و باید پزشک یا منشی
     * خودشان لغو کنند (FR-31).
     */
    @Transactional
    public void addLeave(Long doctorId, Long actorUserId, LocalDate startDate, LocalDate endDate) {
        if (startDate.isBefore(LocalDate.now())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "تاریخ شروع مرخصی نمی‌تواند در گذشته باشد");
        }
        if (endDate.isBefore(startDate)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "تاریخ پایان مرخصی نمی‌تواند قبل از تاریخ شروع باشد");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "کاربر یافت نشد"));

        LocalDateTime from = startDate.atStartOfDay();
        LocalDateTime to = endDate.plusDays(1).atStartOfDay();

        DoctorLeave leave = new DoctorLeave();
        leave.setDoctor(doctor);
        leave.setStartAt(from);
        leave.setEndAt(to);
        leave.setCreatedBy(actor);
        doctorLeaveRepository.save(leave);

        auditLogService.log(actorUserId, null, AuditLogService.ADD_LEAVE, "doctor_leave", leave.getId(),
                "from=" + startDate + ",to=" + endDate);

        List<TimeSlot> slots = timeSlotRepository.findByDoctorIdAndStartAtBetweenOrderByStartAt(doctorId, from, to);
        for (TimeSlot slot : slots) {
            if (slot.getStatus() == SlotStatus.AVAILABLE && slot.getStartAt().isBefore(to)) {
                slot.setStatus(SlotStatus.BLOCKED);
                timeSlotRepository.save(slot);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> getLeavesForDoctor(Long doctorId) {
        return doctorLeaveRepository.findByDoctorIdOrderByStartAtDesc(doctorId).stream()
                .map(leave -> new LeaveResponse(
                        leave.getId(),
                        leave.getStartAt().toLocalDate(),
                        // endAt مرز انحصاری است (۰۰:۰۰ روز بعد)؛ یک لحظه قبل از آن، آخرین روز مرخصی است
                        leave.getEndAt().minusNanos(1).toLocalDate(),
                        leave.getCreatedBy().getFirstName() + " " + leave.getCreatedBy().getLastName()
                ))
                .collect(Collectors.toList());
    }

    public long countBookedAppointmentsInRange(Long doctorId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime from = startDate.atStartOfDay();
        LocalDateTime to = endDate.plusDays(1).atStartOfDay();
        return appointmentRepository.countBookedAppointmentsInRange(doctorId, from, to);
    }

    public List<TimeSlot> getAvailableSlotsForDoctor(Long doctorId) {
        return timeSlotRepository.findByDoctorIdAndStatus(doctorId, SlotStatus.AVAILABLE);
    }

    /** زمان‌های آزادی که هنوز شروع نشده‌اند. */
    public List<TimeSlot> getUpcomingAvailableSlots(Long doctorId) {
        LocalDateTime now = LocalDateTime.now();
        return getAvailableSlotsForDoctor(doctorId).stream()
                .filter(slot -> slot.getStartAt().isAfter(now))
                .toList();
    }

    /** NFR-22: پزشک ناموجود یا غیرتأییدشده (PENDING/REJECTED/INACTIVE) لیست خالی می‌گیرد. */
    public List<TimeSlot> getPublicSlots(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null || doctor.getApprovalStatus() != ApprovalStatus.APPROVED) {
            return List.of();
        }
        return getUpcomingAvailableSlots(doctorId);
    }

    @Transactional
    public void deleteSlot(Long slotId, Long doctorId, Long actorUserId) {
        TimeSlot slot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "زمان مورد نظر یافت نشد"));

        if (!slot.getDoctor().getId().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "شما مجاز به حذف این زمان نیستید");
        }

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "فقط زمان‌های آزاد قابل حذف هستند");
        }

        timeSlotRepository.delete(slot);
        auditLogService.log(actorUserId, null, AuditLogService.DELETE_SLOT, "time_slot", slotId, null);
    }

    @Transactional
    public void deleteSlotsByDate(Long doctorId, Long actorUserId, LocalDate date) {
        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        List<TimeSlot> slots = timeSlotRepository.findByDoctorIdAndStatusAndStartAtBetweenOrderByStartAt(
                doctorId, SlotStatus.AVAILABLE, from, to);

        if (slots.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "هیچ زمان آزادی در این تاریخ یافت نشد");
        }

        timeSlotRepository.deleteAll(slots);
        auditLogService.log(actorUserId, null, AuditLogService.DELETE_SLOT, "doctor", doctorId,
                "date=" + date + ",count=" + slots.size());
    }
}
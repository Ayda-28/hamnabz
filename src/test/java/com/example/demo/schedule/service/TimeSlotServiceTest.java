package com.example.demo.schedule.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.TimeSlot;
import com.example.demo.repository.DoctorLeaveRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.TimeSlotRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.user.service.AuditLogService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** FR-47: تغییر برنامه‌ی حضور (ساخت زمان‌ها و ثبت مرخصی) در لاگ حسابرسی ثبت می‌شود. */
class TimeSlotServiceTest {

    private static final Long DOCTOR_ID = 7L;
    private static final Long ACTOR_ID = 70L;

    private TimeSlotRepository slots;
    private DoctorRepository doctors;
    private DoctorLeaveRepository leaves;
    private UserRepository users;
    private AuditLogService audit;
    private TimeSlotService service;

    @BeforeEach
    void setUp() {
        slots = mock(TimeSlotRepository.class);
        doctors = mock(DoctorRepository.class);
        leaves = mock(DoctorLeaveRepository.class);
        users = mock(UserRepository.class);
        audit = mock(AuditLogService.class);
        service = new TimeSlotService(slots, doctors, leaves, users, audit);

        Doctor doctor = TestData.doctor(DOCTOR_ID, TestData.user(ACTOR_ID, "سارا", "رضایی", "09120000007"), "قلب");
        when(doctors.findById(DOCTOR_ID)).thenReturn(Optional.of(doctor));
        when(users.findById(ACTOR_ID)).thenReturn(Optional.of(doctor.getUser()));
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));
    }

    private TimeSlotGenerateRequest request() {
        TimeSlotGenerateRequest r = new TimeSlotGenerateRequest();
        r.dates = List.of(LocalDate.now().plusDays(3));
        r.startTime = LocalTime.of(9, 0);
        r.endTime = LocalTime.of(11, 0);
        r.durationMinutes = 30;
        return r;
    }

    @Test
    void generatingSlotsIsAuditLogged() {
        List<TimeSlot> created = service.generateSlots(DOCTOR_ID, ACTOR_ID, request());

        assertEquals(4, created.size());
        verify(audit).log(eq(ACTOR_ID), isNull(), eq("GENERATE_SLOTS"), eq("doctor"), eq(DOCTOR_ID), eq("slots=4"));
    }

    @Test
    void nothingIsLoggedWhenNoSlotWasCreated() {
        when(slots.existsByDoctorIdAndStartAt(eq(DOCTOR_ID), any())).thenReturn(true);

        List<TimeSlot> created = service.generateSlots(DOCTOR_ID, ACTOR_ID, request());

        assertTrue(created.isEmpty());
        verifyNoInteractions(audit);
    }

    @Test
    void addingLeaveIsAuditLogged() {
        LocalDate from = LocalDate.now().plusDays(5);
        LocalDate to = LocalDate.now().plusDays(7);

        service.addLeave(DOCTOR_ID, ACTOR_ID, from, to);

        verify(audit).log(eq(ACTOR_ID), isNull(), eq("ADD_LEAVE"), eq("doctor_leave"), any(),
                eq("from=" + from + ",to=" + to));
    }

    @Test
    void invalidLeaveRangeIsNotLogged() {
        LocalDate from = LocalDate.now().plusDays(7);
        LocalDate to = LocalDate.now().plusDays(5);

        assertThrows(RuntimeException.class, () -> service.addLeave(DOCTOR_ID, ACTOR_ID, from, to));

        verifyNoInteractions(audit);
    }
}

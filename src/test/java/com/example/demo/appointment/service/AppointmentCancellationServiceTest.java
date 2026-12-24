package com.example.demo.appointment.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.user.User;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.schedule.repository.DoctorLeaveRepository;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.audit.service.AuditLogService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** سرویس مشترک لغو نوبت (B2-1). */
class AppointmentCancellationServiceTest {

    private static final Long ACTOR_ID = 100L;

    private AppointmentRepository appointments;
    private TimeSlotRepository slots;
    private UserRepository users;
    private AuditLogService audit;
    private DoctorLeaveRepository leaves;
    private AppointmentCancellationService service;
    private User actor;

    @BeforeEach
    void setUp() {
        appointments = mock(AppointmentRepository.class);
        slots = mock(TimeSlotRepository.class);
        users = mock(UserRepository.class);
        audit = mock(AuditLogService.class);
        leaves = mock(DoctorLeaveRepository.class);
        service = new AppointmentCancellationService(appointments, slots, users, audit, leaves);

        actor = TestData.user(ACTOR_ID, "منشی", "نمونه", "09120000100");
        when(users.getReferenceById(ACTOR_ID)).thenReturn(actor);
    }

    private Appointment appointment(SlotStatus slotStatus) {
        User doctorUser = TestData.user(70L, "سارا", "رضایی", "09120000007");
        Doctor doctor = TestData.doctor(7L, doctorUser, "قلب و عروق");
        Patient patient = TestData.patient(1L, TestData.user(200L, "علی", "احمدی", "09120000001"));
        TimeSlot slot = TestData.slot(9L, doctor, LocalDateTime.now().plusDays(2), slotStatus);
        return TestData.appointment(50L, slot, patient, AppointmentStatus.RESERVED);
    }

    @Test
    void cancelMarksAppointmentAndFreesBookedSlot() {
        Appointment a = appointment(SlotStatus.BOOKED);

        service.cancel(a, ACTOR_ID, "  تغییر برنامه ", SlotStatus.AVAILABLE, "STAFF");

        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
        assertSame(actor, a.getCancelledBy());
        assertNotNull(a.getCancelledAt());
        assertEquals("تغییر برنامه", a.getCancelReason());
        assertEquals(SlotStatus.AVAILABLE, a.getSlot().getStatus());
        verify(appointments).save(a);
        verify(slots).save(a.getSlot());
    }

    @Test
    void cancelCanBlockTheSlotInsteadOfFreeingIt() {
        Appointment a = appointment(SlotStatus.BOOKED);

        service.cancel(a, ACTOR_ID, null, SlotStatus.BLOCKED, "STAFF");

        assertEquals(SlotStatus.BLOCKED, a.getSlot().getStatus());
        assertNull(a.getCancelReason());
    }

    @Test
    void slotThatIsNotBookedIsLeftUntouched() {
        Appointment a = appointment(SlotStatus.BLOCKED);

        service.cancel(a, ACTOR_ID, "x", SlotStatus.AVAILABLE, "STAFF");

        assertEquals(SlotStatus.BLOCKED, a.getSlot().getStatus());
        verify(slots, never()).save(any());
    }

    @Test
    void cancelDuringDoctorLeaveBlocksTheSlot() {
        Appointment a = appointment(SlotStatus.BOOKED);
        when(leaves.isOnLeave(a.getSlot())).thenReturn(true);

        service.cancel(a, ACTOR_ID, null, SlotStatus.AVAILABLE, "PATIENT");

        assertEquals(SlotStatus.BLOCKED, a.getSlot().getStatus());
    }

    @Test
    void blankReasonIsStoredAsNull() {
        Appointment a = appointment(SlotStatus.BOOKED);

        service.cancel(a, ACTOR_ID, "   ", SlotStatus.AVAILABLE, "STAFF");

        assertNull(a.getCancelReason());
    }

    @Test
    void cancelIsAuditLoggedWithTheRole() {
        Appointment a = appointment(SlotStatus.BOOKED);
        service.cancel(a, ACTOR_ID, null, SlotStatus.AVAILABLE, "SECRETARY");
        verify(audit).log(eq(ACTOR_ID), eq(1L), eq("CANCEL_APPOINTMENT"), eq("appointment"),
                eq(50L), eq("by=SECRETARY"));

        Appointment b = appointment(SlotStatus.BOOKED);
        service.cancel(b, ACTOR_ID, null, SlotStatus.AVAILABLE, "PATIENT");
        verify(audit).log(eq(ACTOR_ID), eq(1L), eq("CANCEL_APPOINTMENT"), eq("appointment"),
                eq(50L), eq("by=PATIENT"));
    }
}

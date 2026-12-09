package com.example.demo.appointment.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.AppointmentStatus;
import com.example.demo.entity.enums.SlotStatus;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.TimeSlotRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.service.AuditLogService;
import com.example.demo.user.service.NotificationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class AppointmentQueryServiceTest {

    private static final Long PATIENT_ID = 1L;
    private static final Long DOCTOR_ID = 7L;
    private static final Long USER_ID = 100L;

    private AppointmentRepository appointmentRepository;
    private TimeSlotRepository timeSlotRepository;
    private UserRepository userRepository;
    private NotificationService notificationService;
    private AuditLogService audit;
    private AppointmentQueryService service;

    private User doctorUser;
    private User patientUser;
    private Doctor doctor;
    private Patient patient;

    @BeforeEach
    void setUp() {
        appointmentRepository = mock(AppointmentRepository.class);
        timeSlotRepository = mock(TimeSlotRepository.class);
        userRepository = mock(UserRepository.class);
        notificationService = mock(NotificationService.class);
        audit = mock(AuditLogService.class);
        service = new AppointmentQueryService(appointmentRepository, timeSlotRepository,
                userRepository, notificationService, audit);

        doctorUser = TestData.user(70L, "سارا", "رضایی", "09120000007");
        patientUser = TestData.user(200L, "علی", "احمدی", "09120000001");
        doctor = TestData.doctor(DOCTOR_ID, doctorUser, "قلب و عروق");
        patient = TestData.patient(PATIENT_ID, patientUser);
    }

    /**
     * نوبتی با زمان و وضعیت داده‌شده می‌سازد و پیدا شدنش با id=50 را شبیه‌سازی
     * می‌کند.
     */
    private Appointment appointment(LocalDateTime start, AppointmentStatus status) {
        TimeSlot slot = TestData.slot(9L, doctor, start, SlotStatus.BOOKED);
        Appointment a = TestData.appointment(50L, slot, patient, status);
        when(appointmentRepository.findById(50L)).thenReturn(Optional.of(a));
        return a;
    }

    @Test
    void patientCanCancelWhenMoreThan24HoursAhead() {
        Appointment a = appointment(LocalDateTime.now().plusDays(2), AppointmentStatus.RESERVED);

        service.cancelByPatient(50L, PATIENT_ID, USER_ID, " تغییر برنامه ");

        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
        assertEquals("تغییر برنامه", a.getCancelReason());
        assertNotNull(a.getCancelledAt());
        assertEquals(SlotStatus.AVAILABLE, a.getSlot().getStatus());
        verify(timeSlotRepository).save(a.getSlot());
        verify(notificationService).createNotification(eq(doctorUser), eq(a), eq("APPOINTMENT_CANCELLED"), anyString());
    }

    @Test
    void patientCannotCancelWithin24Hours() {
        Appointment a = appointment(LocalDateTime.now().plusHours(5), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelByPatient(50L, PATIENT_ID, USER_ID, null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(AppointmentStatus.RESERVED, a.getStatus());
        assertEquals(SlotStatus.BOOKED, a.getSlot().getStatus());
        verify(appointmentRepository, never()).save(any());
        verify(timeSlotRepository, never()).save(any());
    }

    @Test
    void patientCannotCancelAnotherPatientsAppointment() {
        appointment(LocalDateTime.now().plusDays(2), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelByPatient(50L, 999L, USER_ID, null));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void alreadyCancelledAppointmentCannotBeCancelledAgain() {
        appointment(LocalDateTime.now().plusDays(2), AppointmentStatus.CANCELLED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelByPatient(50L, PATIENT_ID, USER_ID, null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void doctorCancelFreesSlotAndNotifiesPatient() {
        Appointment a = appointment(LocalDateTime.now().plusHours(3), AppointmentStatus.RESERVED);

        service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "CANCELLED", "مرخصی");

        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
        assertEquals("مرخصی", a.getCancelReason());
        assertEquals(SlotStatus.AVAILABLE, a.getSlot().getStatus());
        verify(notificationService).createNotification(eq(patientUser), eq(a), eq("APPOINTMENT_CANCELLED"), anyString());
    }

    @Test
    void doctorCanCompleteAppointmentBeforeItsScheduledTime() {
        Appointment a = appointment(LocalDateTime.now().plusDays(1), AppointmentStatus.RESERVED);

        service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "COMPLETED", null);

        assertEquals(AppointmentStatus.COMPLETED, a.getStatus());
        assertEquals(SlotStatus.BOOKED, a.getSlot().getStatus());
        verify(appointmentRepository).save(a);
    }

    @Test
    void doctorCanCompletePastAppointment() {
        Appointment a = appointment(LocalDateTime.now().minusHours(1), AppointmentStatus.RESERVED);

        service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "COMPLETED", null);

        assertEquals(AppointmentStatus.COMPLETED, a.getStatus());
    }

    @Test
    void doctorCannotChangeAnotherDoctorsAppointment() {
        appointment(LocalDateTime.now().minusHours(1), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.changeStatusByDoctor(50L, 8L, USER_ID, "COMPLETED", null));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void doctorCannotChangeStatusOfCompletedAppointment() {
        appointment(LocalDateTime.now().minusHours(1), AppointmentStatus.COMPLETED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "CANCELLED", null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void invalidStatusIsRejected() {
        appointment(LocalDateTime.now().plusDays(1), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "RESERVED", null));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void appointmentViewContainsNamesAndPatientPhone() {
        Appointment a = appointment(LocalDateTime.now().plusDays(1), AppointmentStatus.RESERVED);
        when(appointmentRepository.findBySlotDoctorIdOrderBySlotStartAtDesc(DOCTOR_ID)).thenReturn(List.of(a));

        List<AppointmentView> views = service.doctorAppointments(DOCTOR_ID);

        assertEquals(1, views.size());
        AppointmentView v = views.get(0);
        assertEquals(50L, v.id());
        assertEquals("سارا رضایی", v.doctorName());
        assertEquals("علی احمدی", v.patientName());
        assertEquals("09120000001", v.patientPhone());
        assertEquals("RESERVED", v.status());
    }

    // ---------------- FR-47: ثبت لاگ حسابرسی
    @Test
    void patientCancelIsAuditLogged() {
        appointment(LocalDateTime.now().plusDays(2), AppointmentStatus.RESERVED);

        service.cancelByPatient(50L, PATIENT_ID, USER_ID, null);

        verify(audit).log(eq(USER_ID), eq(PATIENT_ID), eq("CANCEL_APPOINTMENT"), eq("appointment"),
                eq(50L), eq("by=PATIENT"));
    }

    @Test
    void doctorCancelIsAuditLogged() {
        appointment(LocalDateTime.now().plusHours(3), AppointmentStatus.RESERVED);

        service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "CANCELLED", null);

        verify(audit).log(eq(USER_ID), eq(PATIENT_ID), eq("CANCEL_APPOINTMENT"), eq("appointment"),
                eq(50L), eq("by=DOCTOR_OR_SECRETARY"));
    }

    @Test
    void doctorCompleteIsAuditLogged() {
        appointment(LocalDateTime.now().plusHours(3), AppointmentStatus.RESERVED);

        service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "COMPLETED", null);

        verify(audit).log(eq(USER_ID), eq(PATIENT_ID), eq("COMPLETE_APPOINTMENT"), eq("appointment"),
                eq(50L), isNull());
    }

    @Test
    void failedCancelIsNotAuditLogged() {
        appointment(LocalDateTime.now().plusHours(5), AppointmentStatus.RESERVED);

        assertThrows(ResponseStatusException.class,
                () -> service.cancelByPatient(50L, PATIENT_ID, USER_ID, null));

        verifyNoInteractions(audit);
    }

    @Test
    void secretaryCancelFreesSlotAndNotifiesPatient() {
        Appointment a = appointment(LocalDateTime.now().plusHours(3), AppointmentStatus.RESERVED);

        service.cancelBySecretary(50L, DOCTOR_ID, USER_ID, "تغییر برنامه پزشک");

        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
        assertEquals("تغییر برنامه پزشک", a.getCancelReason());
        assertEquals(SlotStatus.AVAILABLE, a.getSlot().getStatus());
        verify(timeSlotRepository).save(a.getSlot());
        verify(notificationService).createNotification(eq(patientUser), eq(a), eq("APPOINTMENT_CANCELLED"), anyString());
    }

    @Test
    void secretaryCannotCancelAnotherDoctorsAppointment() {
        appointment(LocalDateTime.now().plusDays(1), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelBySecretary(50L, 8L, USER_ID, null));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void secretaryCannotCancelPastAppointment() {
        Appointment a = appointment(LocalDateTime.now().minusHours(1), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelBySecretary(50L, DOCTOR_ID, USER_ID, null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(AppointmentStatus.RESERVED, a.getStatus());
    }

    @Test
    void secretaryCannotCancelAnAlreadyCancelledAppointment() {
        appointment(LocalDateTime.now().plusDays(1), AppointmentStatus.CANCELLED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelBySecretary(50L, DOCTOR_ID, USER_ID, null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void doctorCannotCancelPastAppointment() {
        Appointment a = appointment(LocalDateTime.now().minusHours(1), AppointmentStatus.RESERVED);
        var ex = assertThrows(ResponseStatusException.class,
                () -> service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "CANCELLED", null));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(AppointmentStatus.RESERVED, a.getStatus());
    }
}

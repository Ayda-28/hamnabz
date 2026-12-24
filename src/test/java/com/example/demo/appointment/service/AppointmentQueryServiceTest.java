package com.example.demo.appointment.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.appointment.config.AppointmentRules;
import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.user.User;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.audit.service.AuditLogService;
import com.example.demo.notification.service.NotificationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    private AppointmentCancellationService cancellationService;
    private AppointmentQueryService service;
    private AppointmentRules rules;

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

        // سرویس واقعی لغو (B2-1) که از mocks بالا استفاده می‌کند
        cancellationService = new AppointmentCancellationService(
                appointmentRepository, timeSlotRepository, userRepository, audit, mock(com.example.demo.schedule.repository.DoctorLeaveRepository.class));

        rules = new AppointmentRules(); // مقدارهای پیش‌فرض: ۲۴ ساعت و ۶۰ دقیقه
        service = new AppointmentQueryService(
                appointmentRepository, notificationService, audit, cancellationService, rules);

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
    void doctorCannotCompleteFutureAppointment() {
        Appointment a = appointment(LocalDateTime.now().plusDays(1), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.changeStatusByDoctor(50L, DOCTOR_ID, USER_ID, "COMPLETED", null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(AppointmentStatus.RESERVED, a.getStatus());
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void doctorCanCompleteAppointmentStartingWithinEarlyWindow() {
        Appointment a = appointment(LocalDateTime.now().plusMinutes(30), AppointmentStatus.RESERVED);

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
        Pageable pageable = PageRequest.of(0, 20);
        when(appointmentRepository.findBySlotDoctorId(DOCTOR_ID, pageable))
                .thenReturn(new PageImpl<>(List.of(a), pageable, 1));

        Page<AppointmentView> views = service.doctorAppointments(DOCTOR_ID, pageable);

        assertEquals(1, views.getTotalElements());
        AppointmentView v = views.getContent().get(0);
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
        appointment(LocalDateTime.now().minusHours(1), AppointmentStatus.RESERVED);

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
    void myAppointmentsIsPagedAndKeepsTotalCount() {
        Appointment a = appointment(LocalDateTime.now().plusDays(3), AppointmentStatus.RESERVED);
        Pageable pageable = PageRequest.of(1, 1);
        // کل ۳ نوبت وجود دارد؛ صفحهٔ دوم (اندازهٔ ۱) فقط یکی را برمی‌گرداند
        when(appointmentRepository.findByPatientId(PATIENT_ID, pageable))
                .thenReturn(new PageImpl<>(List.of(a), pageable, 3));

        Page<AppointmentView> page = service.myAppointments(PATIENT_ID, pageable);

        assertEquals(3, page.getTotalElements());
        assertEquals(1, page.getContent().size());
        assertEquals("علی احمدی", page.getContent().get(0).patientName());
    }

    @Test
    void myAppointmentsWithNoAppointmentsIsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 20);
        when(appointmentRepository.findByPatientId(PATIENT_ID, pageable))
                .thenReturn(Page.empty(pageable));

        Page<AppointmentView> page = service.myAppointments(PATIENT_ID, pageable);

        assertEquals(0, page.getTotalElements());
        assertTrue(page.getContent().isEmpty());
    }

    // NFR-24: حداقل ساعت لغو از تنظیمات می‌آید

    @Test
    void cancelWindowComesFromRules_largerWindowRejectsWhatDefaultAllows() {
        // ۳۰ ساعت مانده: با ۲۴ ساعت مجاز است، با ۴۸ ساعت نه
        rules.setPatientCancelMinHours(48);
        Appointment a = appointment(LocalDateTime.now().plusHours(30), AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelByPatient(50L, PATIENT_ID, USER_ID, null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertTrue(ex.getReason().contains("48"));
        assertEquals(AppointmentStatus.RESERVED, a.getStatus());
    }

    @Test
    void cancelWindowComesFromRules_smallerWindowAllowsWhatDefaultRejects() {
        // ۵ ساعت مانده: با ۲۴ ساعت رد می‌شود، با ۲ ساعت مجاز است
        rules.setPatientCancelMinHours(2);
        Appointment a = appointment(LocalDateTime.now().plusHours(5), AppointmentStatus.RESERVED);

        service.cancelByPatient(50L, PATIENT_ID, USER_ID, null);

        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
    }
}
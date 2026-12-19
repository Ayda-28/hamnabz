package com.example.demo.record.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.notification.service.NotificationService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.record.domain.Prescription;
import com.example.demo.record.domain.PrescriptionVersion;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.record.domain.Visit;
import com.example.demo.record.domain.VisitVersion;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.record.repository.PrescriptionRepository;
import com.example.demo.record.repository.PrescriptionVersionRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.record.repository.VisitRepository;
import com.example.demo.record.repository.VisitVersionRepository;
import com.example.demo.record.dto.VisitRequest;
import com.example.demo.appointment.config.AppointmentRules;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class VisitServiceTest {

    private static final Long DOCTOR_ID = 7L;
    private static final Long USER_ID = 100L;

    private AppointmentRepository appointments;
    private VisitRepository visits;
    private VisitVersionRepository visitVersions;
    private PrescriptionRepository prescriptions;
    private PrescriptionVersionRepository prescriptionVersions;
    private UserRepository users;
    private AuditLogService audit;
    private NotificationService notifications;
    private VisitService service;

    private Doctor doctor;
    private Patient patient;

    @BeforeEach
    void setUp() {
        appointments = mock(AppointmentRepository.class);
        visits = mock(VisitRepository.class);
        visitVersions = mock(VisitVersionRepository.class);
        prescriptions = mock(PrescriptionRepository.class);
        prescriptionVersions = mock(PrescriptionVersionRepository.class);
        users = mock(UserRepository.class);
        audit = mock(AuditLogService.class);
        notifications = mock(NotificationService.class);
        service = new VisitService(appointments, visits, visitVersions, prescriptions,
                prescriptionVersions, users, audit, notifications, new AppointmentRules());

        doctor = TestData.doctor(DOCTOR_ID, TestData.user(70L, "سارا", "رضایی", "09120000007"), "قلب");
        patient = TestData.patient(1L, TestData.user(200L, "علی", "احمدی", "09120000001"));

        // save ردیف جدید را با شناسه برمی‌گرداند (مثل IDENTITY در دیتابیس)
        when(visits.save(any(Visit.class))).thenAnswer(i -> {
            Visit v = i.getArgument(0);
            v.setId(11L);
            return v;
        });
        when(prescriptions.save(any(Prescription.class))).thenAnswer(i -> {
            Prescription p = i.getArgument(0);
            p.setId(21L);
            return p;
        });
    }

    private Appointment appointment(AppointmentStatus status) {
        TimeSlot slot = TestData.slot(9L, doctor, LocalDateTime.now().plusMinutes(30), SlotStatus.BOOKED);
        Appointment a = TestData.appointment(50L, slot, patient, status);
        when(appointments.findById(50L)).thenReturn(Optional.of(a));
        return a;
    }

    @Test
    void recordingVisitCompletesReservedAppointmentAndCreatesFirstVersion() {
        Appointment a = appointment(AppointmentStatus.RESERVED);

        var response = service.record(USER_ID, DOCTOR_ID, 50L, new VisitRequest(" تنگی نفس ", null, null));

        assertEquals(11L, response.visitId());
        assertEquals(1, response.visitVersionNo());
        assertNull(response.prescriptionVersionNo());
        assertEquals(AppointmentStatus.COMPLETED, a.getStatus());
        verify(appointments).save(a);

        ArgumentCaptor<VisitVersion> captor = ArgumentCaptor.forClass(VisitVersion.class);
        verify(visitVersions).save(captor.capture());
        assertEquals((short) 1, captor.getValue().getVersionNo());
        assertEquals("تنگی نفس", captor.getValue().getPatientCondition());
        // treatment_actions در دیتابیس NOT NULL است
        assertEquals("", captor.getValue().getTreatmentActions());
        verify(audit).log(eq(USER_ID), eq(1L), eq("RECORD_VISIT"), eq("visit"), eq(11L), isNull());
        // بدون نسخه، رویداد ثبت نسخه لاگ نمی‌شود
        verify(audit, never()).log(any(), any(), eq("RECORD_PRESCRIPTION"), any(), any(), any());
        verifyNoInteractions(prescriptionVersions);
        // ثبت اول ویزیت ویرایش نیست، پس بیمار اعلان نمی‌گیرد
        verifyNoInteractions(notifications);
    }

    @Test
    void recordingVisitForFutureAppointmentIsRejected() {
        TimeSlot slot = TestData.slot(9L, doctor, LocalDateTime.now().plusDays(1), SlotStatus.BOOKED);
        Appointment a = TestData.appointment(50L, slot, patient, AppointmentStatus.RESERVED);
        when(appointments.findById(50L)).thenReturn(Optional.of(a));

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.record(USER_ID, DOCTOR_ID, 50L, new VisitRequest("تنگی نفس", null, null)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(AppointmentStatus.RESERVED, a.getStatus());
        verifyNoInteractions(visits);
    }

    @Test
    void correctionAddsNewVersionWithoutTouchingStatus() {
        Appointment a = appointment(AppointmentStatus.COMPLETED);

        Visit visit = new Visit();
        visit.setId(11L);
        when(visits.findByAppointmentId(50L)).thenReturn(Optional.of(visit));

        VisitVersion v1 = new VisitVersion();
        v1.setVersionNo((short) 1);
        when(visitVersions.findFirstByVisitIdOrderByVersionNoDesc(11L)).thenReturn(Optional.of(v1));

        Prescription prescription = new Prescription();
        prescription.setId(21L);
        when(prescriptions.findByVisitId(11L)).thenReturn(List.of(prescription));
        PrescriptionVersion pv1 = new PrescriptionVersion();
        pv1.setVersionNo((short) 1);
        when(prescriptionVersions.findFirstByPrescriptionIdOrderByVersionNoDesc(21L)).thenReturn(Optional.of(pv1));

        var response = service.record(USER_ID, DOCTOR_ID, 50L, new VisitRequest("اصلاح شد", "استراحت", "آتنولول"));

        assertEquals(2, response.visitVersionNo());
        assertEquals(2, response.prescriptionVersionNo());
        assertEquals(AppointmentStatus.COMPLETED, a.getStatus());
        verify(appointments, never()).save(any());
        verify(visits, never()).save(any());
        verify(prescriptions, never()).save(any());
        // ویرایش ویزیت باید به بیمار اعلان بدهد
        verify(notifications).createNotification(eq(patient.getUser()), eq(a), eq("VISIT_EDITED"), anyString());
    }

    @Test
    void prescriptionIsOptionalButCreatedWhenGiven() {
        appointment(AppointmentStatus.RESERVED);

        var response = service.record(USER_ID, DOCTOR_ID, 50L, new VisitRequest("خوب", "", "آسپرین"));

        assertEquals(1, response.prescriptionVersionNo());
        ArgumentCaptor<PrescriptionVersion> captor = ArgumentCaptor.forClass(PrescriptionVersion.class);
        verify(prescriptionVersions).save(captor.capture());
        assertEquals("آسپرین", captor.getValue().getPrescriptionText());
        // FR-47: ثبت نسخه همراه با کاربر انجام‌دهنده لاگ می‌شود
        verify(audit).log(eq(USER_ID), eq(1L), eq("RECORD_PRESCRIPTION"), eq("prescription"), eq(21L), isNull());
    }

    @Test
    void cancelledAppointmentCannotHaveVisit() {
        appointment(AppointmentStatus.CANCELLED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.record(USER_ID, DOCTOR_ID, 50L, new VisitRequest("x", null, null)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verifyNoInteractions(visits);
    }

    @Test
    void anotherDoctorsAppointmentIsNotFound() {
        appointment(AppointmentStatus.RESERVED);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.record(USER_ID, 8L, 50L, new VisitRequest("x", null, null)));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}

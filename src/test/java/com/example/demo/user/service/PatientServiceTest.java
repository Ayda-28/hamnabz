package com.example.demo.user.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.notification.service.NotificationService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.appointment.service.AppointmentCancellationService;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.user.User;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.user.dto.PatientProfileRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

class PatientServiceTest {

    private PatientRepository patients;
    private UserRepository users;
    private PasswordEncoder passwordEncoder;
    private AppointmentRepository appointments;
    private AppointmentCancellationService cancellationService;
    private NotificationService notificationService;
    private AuditLogService auditLogService;
    private PatientService service;

    private User user;
    private Patient patient;

    @BeforeEach
    void setUp() {
        patients = mock(PatientRepository.class);
        users = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        appointments = mock(AppointmentRepository.class);
        cancellationService = mock(AppointmentCancellationService.class);
        notificationService = mock(NotificationService.class);
        auditLogService = mock(AuditLogService.class);

        service = new PatientService(patients, users, passwordEncoder,
                appointments, cancellationService, notificationService, auditLogService);

        user = TestData.user(10L, "علی", "احمدی", "09120000001");
        patient = TestData.patient(1L, user);
        patient.setNationalCode("1234567890");
        when(patients.findByUserId(10L)).thenReturn(Optional.of(patient));
        // ↓ این خط اضافه شد تا deleteAccount بتواند user را پیدا کند
        when(users.findById(10L)).thenReturn(Optional.of(user));
    }

    private PatientProfileRequest request(String nationalCode) {
        PatientProfileRequest r = new PatientProfileRequest();
        r.setFirstName("رضا");
        r.setLastName("کریمی");
        r.setNationalCode(nationalCode);
        r.setPhone("09129999999");
        return r;
    }

    // ---------------- تست‌های موجود (updateProfile / getProfile) ----------------

    @Test
    void updateProfileChangesUserAndPatientFields() {
        var response = service.updateProfile(10L, request("0987654321"));

        assertNotNull(response);
        assertEquals("رضا", user.getFirstName());
        assertEquals("کریمی", user.getLastName());
        assertEquals("09129999999", user.getPhone());
        assertEquals("0987654321", patient.getNationalCode());
        verify(users).save(user);
        verify(patients).save(patient);
    }

    @Test
    void updateProfileWithSameNationalCodeSkipsDuplicateCheck() {
        service.updateProfile(10L, request("1234567890"));

        verify(patients, never()).existsByNationalCode(any());
        verify(patients).save(patient);
    }

    @Test
    void updateProfileWithNationalCodeOfAnotherPatientIsConflict() {
        when(patients.existsByNationalCode("0987654321")).thenReturn(true);

        var ex = assertThrows(BusinessException.class,
                () -> service.updateProfile(10L, request("0987654321")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("علی", user.getFirstName());
        assertEquals("1234567890", patient.getNationalCode());
        verify(users, never()).save(any());
        verify(patients, never()).save(any());
    }

    @Test
    void updateProfileWithPhoneOfAnotherUserIsConflict() {
        when(users.existsByPhone("09129999999")).thenReturn(true);

        var ex = assertThrows(BusinessException.class,
                () -> service.updateProfile(10L, request("1234567890")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(users, never()).save(any());
        verify(patients, never()).save(any());
    }

    @Test
    void updateProfileOfUnknownPatientIsNotFound() {
        when(patients.findByUserId(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class,
                () -> service.updateProfile(99L, request("0987654321")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void getProfileReturnsOwnData() {
        assertNotNull(service.getProfile(10L));
        verify(patients).findByUserId(10L);
    }

    @Test
    void getProfileOfUnknownPatientIsNotFound() {
        when(patients.findByUserId(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class, () -> service.getProfile(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    // ---------------- تست‌های B1-11: حذف حساب بیمار ----------------

    private Appointment buildAppointment(Long id, Long doctorUserId) {
        User doctorUser = TestData.user(doctorUserId, "سارا", "رضایی", "09120000007");
        Doctor doctor = TestData.doctor(7L, doctorUser, "قلب و عروق");
        TimeSlot slot = TestData.slot(9L, doctor, LocalDateTime.now().plusDays(2), SlotStatus.BOOKED);
        return TestData.appointment(id, slot, patient, AppointmentStatus.RESERVED);
    }

    @Test
    void deleteAccountWithWrongPassword_IsBadRequest() {
        user.setPasswordHash("hashed");
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        var ex = assertThrows(BusinessException.class,
                () -> service.deleteAccount(10L, "wrong"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("رمز عبور صحیح نیست", ex.getMessage());

        verify(users, never()).save(any());
        verify(cancellationService, never()).cancel(any(), any(), any(), any(), any());
        verify(auditLogService, never()).log(any(), any(), any(), any(), any(), any());
    }

    @Test
    void deleteAccountWithCorrectPassword_DeactivatesAndSoftDeletes() {
        user.setPasswordHash("hashed");
        when(passwordEncoder.matches("right", "hashed")).thenReturn(true);
        when(appointments.findByPatientIdAndStatusAndSlotStartAtAfter(
                eq(1L), eq(AppointmentStatus.RESERVED), any(LocalDateTime.class)))
                .thenReturn(List.of());

        service.deleteAccount(10L, "right");

        assertFalse(user.isActive());
        assertNotNull(user.getDeletedAt());
        verify(users).save(user);
    }

    @Test
    void deleteAccountCancelsUpcomingAppointmentsAndNotifiesDoctors() {
        user.setPasswordHash("hashed");
        when(passwordEncoder.matches("right", "hashed")).thenReturn(true);

        Appointment appt = buildAppointment(100L, 70L);
        when(appointments.findByPatientIdAndStatusAndSlotStartAtAfter(
                eq(1L), eq(AppointmentStatus.RESERVED), any(LocalDateTime.class)))
                .thenReturn(List.of(appt));

        service.deleteAccount(10L, "right");

        verify(cancellationService).cancel(
                eq(appt), eq(10L), eq("حذف حساب بیمار"), eq(SlotStatus.AVAILABLE), eq("PATIENT"));
        verify(notificationService).createNotification(eq(70L), anyString());
    }

    @Test
    void deleteAccountRecordsAuditLog() {
        user.setPasswordHash("hashed");
        when(passwordEncoder.matches("right", "hashed")).thenReturn(true);
        when(appointments.findByPatientIdAndStatusAndSlotStartAtAfter(
                eq(1L), eq(AppointmentStatus.RESERVED), any(LocalDateTime.class)))
                .thenReturn(List.of(buildAppointment(100L, 70L)));

        service.deleteAccount(10L, "right");

        verify(auditLogService).log(
                eq(10L), eq(1L), eq(AuditLogService.DELETE_ACCOUNT),
                eq("patient"), eq(1L), contains("upcoming_cancelled=1"));
    }

    @Test
    void deleteAccountOfUnknownUserIsUnauthorized() {
        when(users.findById(999L)).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class,
                () -> service.deleteAccount(999L, "right"));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void deleteAccountOfUnknownPatientIsNotFound() {
        user.setPasswordHash("hashed");
        when(passwordEncoder.matches("right", "hashed")).thenReturn(true);
        when(patients.findByUserId(999L)).thenReturn(Optional.empty());
        when(users.findById(999L)).thenReturn(Optional.of(user));

        var ex = assertThrows(BusinessException.class,
                () -> service.deleteAccount(999L, "right"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
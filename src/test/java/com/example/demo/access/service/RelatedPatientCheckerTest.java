package com.example.demo.access.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.user.repository.AccessRevocationRepository;
import com.example.demo.appointment.repository.AppointmentRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RelatedPatientCheckerTest {

    private AppointmentRepository appointments;
    private AccessRevocationRepository revocations;
    private RelatedPatientChecker checker;

    @BeforeEach
    void setUp() {
        appointments = mock(AppointmentRepository.class);
        revocations = mock(AccessRevocationRepository.class);
        checker = new RelatedPatientChecker(appointments, revocations);
    }

    @Test
    void patientWithRelatedAppointmentIsRelated() {
        when(revocations.existsByPatientIdAndDoctorIdAndRestoredAtIsNull(1L, 7L)).thenReturn(false);
        when(appointments.countRelatedAppointments(eq(7L), eq(1L), any(LocalDateTime.class))).thenReturn(2L);

        assertTrue(checker.isRelatedPatient(7L, 1L));
    }

    @Test
    void patientWithoutAppointmentIsNotRelated() {
        when(revocations.existsByPatientIdAndDoctorIdAndRestoredAtIsNull(1L, 7L)).thenReturn(false);
        when(appointments.countRelatedAppointments(eq(7L), eq(1L), any(LocalDateTime.class))).thenReturn(0L);

        assertFalse(checker.isRelatedPatient(7L, 1L));
    }

    @Test
    void revokedAccessWinsOverAppointment() {
        when(revocations.existsByPatientIdAndDoctorIdAndRestoredAtIsNull(1L, 7L)).thenReturn(true);

        assertFalse(checker.isRelatedPatient(7L, 1L));
        verifyNoInteractions(appointments);
    }
}

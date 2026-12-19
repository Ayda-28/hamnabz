package com.example.demo.access.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.user.domain.AccessRevocation;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.user.repository.AccessRevocationRepository;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.PatientRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class AccessRevocationServiceTest {

    private AccessRevocationRepository repository;
    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;
    private AccessRevocationService service;

    private Patient patient;
    private Doctor doctor;

    @BeforeEach
    void setUp() {
        repository = mock(AccessRevocationRepository.class);
        patientRepository = mock(PatientRepository.class);
        doctorRepository = mock(DoctorRepository.class);
        service = new AccessRevocationService(repository, patientRepository, doctorRepository);

        patient = TestData.patient(1L, TestData.user(10L, "علی", "احمدی", "09120000001"));
        doctor = TestData.doctor(7L, TestData.user(70L, "سارا", "رضایی", "09120000007"), "قلب");
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(doctor));
    }

    @Test
    void revokeCreatesActiveRevocation() {
        when(repository.findByPatientIdAndDoctorId(1L, 7L)).thenReturn(Optional.empty());

        service.revoke(1L, 7L);

        ArgumentCaptor<AccessRevocation> captor = ArgumentCaptor.forClass(AccessRevocation.class);
        verify(repository).save(captor.capture());
        AccessRevocation saved = captor.getValue();
        assertSame(patient, saved.getPatient());
        assertSame(doctor, saved.getDoctor());
        assertNotNull(saved.getRevokedAt());
        assertNull(saved.getRestoredAt());
    }

    @Test
    void revokeAgainReactivatesRestoredRevocation() {
        AccessRevocation old = new AccessRevocation();
        old.setId(3L);
        old.setPatient(patient);
        old.setDoctor(doctor);
        old.setRevokedAt(LocalDateTime.now().minusDays(3));
        old.setRestoredAt(LocalDateTime.now().minusDays(1));
        when(repository.findByPatientIdAndDoctorId(1L, 7L)).thenReturn(Optional.of(old));

        service.revoke(1L, 7L);

        assertNull(old.getRestoredAt());
        verify(repository).save(old);
    }

    @Test
    void revokeWhenAlreadyRevokedDoesNothing() {
        AccessRevocation active = new AccessRevocation();
        active.setId(3L);
        active.setRevokedAt(LocalDateTime.now().minusDays(1));
        when(repository.findByPatientIdAndDoctorId(1L, 7L)).thenReturn(Optional.of(active));

        service.revoke(1L, 7L);

        verify(repository, never()).save(any());
    }

    @Test
    void revokeUnknownDoctorIsNotFound() {
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResponseStatusException.class, () -> service.revoke(1L, 99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void restoreSetsRestoredAt() {
        AccessRevocation revocation = new AccessRevocation();
        revocation.setRevokedAt(LocalDateTime.now().minusDays(1));
        when(repository.findByPatientIdAndDoctorId(1L, 7L)).thenReturn(Optional.of(revocation));

        service.restore(1L, 7L);

        assertNotNull(revocation.getRestoredAt());
        verify(repository).save(revocation);
    }

    @Test
    void restoreWithoutRevocationIsNotFound() {
        when(repository.findByPatientIdAndDoctorId(1L, 7L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResponseStatusException.class, () -> service.restore(1L, 7L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}

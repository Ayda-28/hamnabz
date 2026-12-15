package com.example.demo.audit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.user.domain.AuditLog;
import com.example.demo.user.domain.Patient;
import com.example.demo.user.User;
import com.example.demo.repository.AuditLogRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.service.AuditLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AuditLogServiceTest {

    private AuditLogRepository logs;
    private UserRepository users;
    private PatientRepository patients;
    private AuditLogService service;

    @BeforeEach
    void setUp() {
        logs = mock(AuditLogRepository.class);
        users = mock(UserRepository.class);
        patients = mock(PatientRepository.class);
        service = new AuditLogService(logs, users, patients);
    }

    @Test
    void logStoresActorTargetAndDetails() {
        User actor = TestData.user(100L, "سارا", "رضایی", "09120000007");
        Patient target = TestData.patient(1L, TestData.user(200L, "علی", "احمدی", "09120000001"));
        when(users.getReferenceById(100L)).thenReturn(actor);
        when(patients.getReferenceById(1L)).thenReturn(target);

        service.log(100L, 1L, AuditLogService.VIEW_MEDICAL_INFO, "patient", 1L, "note");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(logs).save(captor.capture());
        AuditLog saved = captor.getValue();
        assertSame(actor, saved.getActorUser());
        assertSame(target, saved.getTargetPatient());
        assertEquals("VIEW_MEDICAL_INFO", saved.getAction());
        assertEquals("patient", saved.getEntityType());
        assertEquals(1L, saved.getEntityId());
        assertEquals("note", saved.getDetails());
    }

    @Test
    void logWithoutActorAndTargetKeepsThemNull() {
        service.log(null, null, AuditLogService.GENERATE_SLOTS, "doctor", 7L, null);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(logs).save(captor.capture());
        assertNull(captor.getValue().getActorUser());
        assertNull(captor.getValue().getTargetPatient());
        verifyNoInteractions(users);
        verifyNoInteractions(patients);
    }
}
package com.example.demo.record.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.record.domain.Consent;
import com.example.demo.user.domain.Patient;
import com.example.demo.record.repository.ConsentRepository;
import com.example.demo.user.repository.PatientRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;

class ConsentServiceTest {

    private ConsentRepository consents;
    private PatientRepository patients;
    private ConsentService service;

    @BeforeEach
    void setUp() {
        consents = mock(ConsentRepository.class);
        patients = mock(PatientRepository.class);
        service = new ConsentService(consents, patients);
    }

    @Test
    void acceptStoresConsentVersionForPatient() {
        Patient patient = TestData.patient(1L, TestData.user(10L, "علی", "احمدی", "09120000001"));
        when(patients.findById(1L)).thenReturn(Optional.of(patient));

        service.accept(1L);

        ArgumentCaptor<Consent> captor = ArgumentCaptor.forClass(Consent.class);
        verify(consents).save(captor.capture());
        assertSame(patient, captor.getValue().getPatient());
        assertEquals("v1.0", captor.getValue().getConsentVersion());
    }

    @Test
    void acceptForUnknownPatientIsNotFound() {
        when(patients.findById(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class, () -> service.accept(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(consents, never()).save(any());
    }

    @Test
    void hasAcceptedDelegatesToRepository() {
        when(consents.existsByPatientId(1L)).thenReturn(true);
        when(consents.existsByPatientId(2L)).thenReturn(false);

        assertTrue(service.hasAccepted(1L));
        assertFalse(service.hasAccepted(2L));
    }
}
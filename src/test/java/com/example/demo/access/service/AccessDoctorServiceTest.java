package com.example.demo.access.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.user.domain.AccessRevocation;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.user.repository.AccessRevocationRepository;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.record.repository.VisitRepository;
import com.example.demo.user.dto.AccessDoctorView;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class AccessDoctorServiceTest {

    @Test
    void listsActiveRelationsAndRevokedDoctorsButNotCancelledOnes() {
        AppointmentRepository appointments = mock(AppointmentRepository.class);
        VisitRepository visits = mock(VisitRepository.class);
        AccessRevocationRepository revocations = mock(AccessRevocationRepository.class);
        AccessDoctorService service = new AccessDoctorService(appointments, visits, revocations);

        Patient patient = TestData.patient(1L, TestData.user(10L, "علی", "احمدی", "09120000001"));
        Doctor related = TestData.doctor(7L, TestData.user(70L, "سارا", "رضایی", "09120000007"), "قلب");
        Doctor cancelledOnly = TestData.doctor(8L, TestData.user(80L, "رضا", "کریمی", "09120000008"), "مغز");
        Doctor revokedDoctor = TestData.doctor(9L, TestData.user(90L, "نگین", "حسینی", "09120000009"), "چشم");

        Appointment reserved = TestData.appointment(1L,
                TestData.slot(1L, related, LocalDateTime.now().plusDays(1), SlotStatus.BOOKED),
                patient, AppointmentStatus.RESERVED);
        Appointment cancelled = TestData.appointment(2L,
                TestData.slot(2L, cancelledOnly, LocalDateTime.now().plusDays(2), SlotStatus.AVAILABLE),
                patient, AppointmentStatus.CANCELLED);
        when(appointments.findByPatientIdOrderBySlotStartAtDesc(1L)).thenReturn(List.of(reserved, cancelled));

        AccessRevocation revocation = new AccessRevocation();
        revocation.setPatient(patient);
        revocation.setDoctor(revokedDoctor);
        revocation.setRevokedAt(LocalDateTime.now().minusDays(1));
        when(revocations.findByPatientId(1L)).thenReturn(List.of(revocation));

        Map<Long, AccessDoctorView> byId = service.list(1L).stream()
                .collect(Collectors.toMap(AccessDoctorView::doctorId, Function.identity()));

        assertEquals(2, byId.size());
        assertFalse(byId.get(7L).revoked());
        assertEquals("قلب", byId.get(7L).specialty());
        assertTrue(byId.get(9L).revoked());
        assertFalse(byId.containsKey(8L));
    }
}

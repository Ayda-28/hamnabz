package com.example.demo.record.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.access.service.RelatedPatientChecker;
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
import com.example.demo.record.repository.PrescriptionRepository;
import com.example.demo.record.repository.PrescriptionVersionRepository;
import com.example.demo.record.repository.VisitRepository;
import com.example.demo.record.repository.VisitVersionRepository;
import com.example.demo.record.dto.VisitView;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class VisitQueryServiceTest {

    private VisitRepository visits;
    private VisitVersionRepository visitVersions;
    private PrescriptionRepository prescriptions;
    private PrescriptionVersionRepository prescriptionVersions;
    private RelatedPatientChecker checker;
    private AuditLogService audit;
    private VisitQueryService service;

    private Visit visit;

    @BeforeEach
    void setUp() {
        visits = mock(VisitRepository.class);
        visitVersions = mock(VisitVersionRepository.class);
        prescriptions = mock(PrescriptionRepository.class);
        prescriptionVersions = mock(PrescriptionVersionRepository.class);
        checker = mock(RelatedPatientChecker.class);
        audit = mock(AuditLogService.class);
        service = new VisitQueryService(visits, visitVersions, prescriptions, prescriptionVersions, checker, audit);

        Doctor doctor = TestData.doctor(7L, TestData.user(70L, "سارا", "رضایی", "09120000007"), "قلب");
        Patient patient = TestData.patient(1L, TestData.user(200L, "علی", "احمدی", "09120000001"));
        TimeSlot slot = TestData.slot(9L, doctor, LocalDateTime.now().minusDays(1), SlotStatus.BOOKED);
        Appointment appointment = TestData.appointment(50L, slot, patient, AppointmentStatus.COMPLETED);

        visit = new Visit();
        visit.setId(11L);
        visit.setAppointment(appointment);
        visit.setDoctor(doctor);
        visit.setPatient(patient);

        VisitVersion version = new VisitVersion();
        version.setVersionNo((short) 2);
        version.setPatientCondition("حال عمومی خوب");
        version.setTreatmentActions("استراحت");
        when(visitVersions.findFirstByVisitIdOrderByVersionNoDesc(11L)).thenReturn(Optional.of(version));

        Prescription prescription = new Prescription();
        prescription.setId(21L);
        PrescriptionVersion pv = new PrescriptionVersion();
        pv.setVersionNo((short) 1);
        pv.setPrescriptionText("آتنولول");
        when(prescriptions.findByVisitId(11L)).thenReturn(List.of(prescription));
        when(prescriptionVersions.findFirstByPrescriptionIdOrderByVersionNoDesc(21L)).thenReturn(Optional.of(pv));
    }

    @Test
    void unrelatedDoctorCannotSeeVisits() {
        when(checker.isRelatedPatient(7L, 1L)).thenReturn(false);

        var ex = assertThrows(ResponseStatusException.class, () -> service.forDoctor(100L, 7L, 1L));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verifyNoInteractions(visits);
        verifyNoInteractions(audit);
    }

    @Test
    void relatedDoctorSeesOwnVisitsAndAccessIsLogged() {
        when(checker.isRelatedPatient(7L, 1L)).thenReturn(true);
        when(visits.findByDoctorIdAndPatientIdOrderByCreatedAtDesc(7L, 1L)).thenReturn(List.of(visit));

        List<VisitView> result = service.forDoctor(100L, 7L, 1L);

        assertEquals(1, result.size());
        VisitView view = result.get(0);
        assertEquals(11L, view.visitId());
        assertEquals(50L, view.appointmentId());
        assertEquals("سارا رضایی", view.doctorName());
        assertEquals(2, view.versionNo());
        assertEquals("حال عمومی خوب", view.patientCondition());
        assertEquals("استراحت", view.treatmentActions());
        assertEquals("آتنولول", view.prescriptionText());
        verify(audit).log(eq(100L), eq(1L), eq("VIEW_VISITS"), eq("patient"), eq(1L), isNull());
    }

    @Test
    void patientSeesOwnVisits() {
        when(visits.findByPatientIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(visit));

        List<VisitView> result = service.forPatient(1L);

        assertEquals(1, result.size());
        verifyNoInteractions(checker);
        verifyNoInteractions(audit);
    }

    @Test
    void visitWithoutAnyVersionIsSkipped() {
        when(visitVersions.findFirstByVisitIdOrderByVersionNoDesc(11L)).thenReturn(Optional.empty());
        when(visits.findByPatientIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(visit));

        assertTrue(service.forPatient(1L).isEmpty());
    }

    @Test
    void visitWithoutPrescriptionHasNullPrescriptionText() {
        when(prescriptions.findByVisitId(11L)).thenReturn(List.of());
        when(visits.findByPatientIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(visit));

        List<VisitView> result = service.forPatient(1L);

        assertNull(result.get(0).prescriptionText());
    }
}

package com.example.demo.record.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.record.domain.MedicalInfo;
import com.example.demo.user.domain.Patient;
import com.example.demo.record.domain.MedicalInfoType;
import com.example.demo.record.repository.MedicalInfoRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.record.dto.MedicalInfoRequest;
import com.example.demo.record.dto.MedicalInfoResponse;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class MedicalInfoServiceTest {

    private MedicalInfoRepository repository;
    private PatientRepository patientRepository;
    private ConsentService consentService;
    private MedicalInfoService service;

    @BeforeEach
    void setUp() {
        repository = mock(MedicalInfoRepository.class);
        patientRepository = mock(PatientRepository.class);
        consentService = mock(ConsentService.class);
        service = new MedicalInfoService(repository, patientRepository, consentService);

        Patient patient = TestData.patient(1L, TestData.user(10L, "علی", "احمدی", "09120000001"));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(repository.save(any(MedicalInfo.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void addWithoutConsentIsForbidden() {
        when(consentService.hasAccepted(1L)).thenReturn(false);
        var request = new MedicalInfoRequest(MedicalInfoType.DISEASE, "فشار خون", null, false);

        var ex = assertThrows(ResponseStatusException.class, () -> service.add(1L, request));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void drugAllergyFlagIsKeptOnlyForAllergyType() {
        when(consentService.hasAccepted(1L)).thenReturn(true);

        MedicalInfoResponse allergy = service.add(1L,
                new MedicalInfoRequest(MedicalInfoType.ALLERGY, "پنی‌سیلین", "  ", true));
        MedicalInfoResponse medication = service.add(1L,
                new MedicalInfoRequest(MedicalInfoType.MEDICATION, "آسپرین", null, true));

        assertTrue(allergy.drugAllergy());
        assertNull(allergy.note());
        assertFalse(medication.drugAllergy());
    }

    @Test
    void titleAndNoteAreTrimmed() {
        when(consentService.hasAccepted(1L)).thenReturn(true);

        MedicalInfoResponse response = service.add(1L,
                new MedicalInfoRequest(MedicalInfoType.DISEASE, "  دیابت  ", "  نوع ۲  ", false));

        assertEquals("دیابت", response.title());
        assertEquals("نوع ۲", response.note());
    }

    @Test
    void updatingAnotherPatientsRecordIsNotFound() {
        when(repository.findByIdAndPatientId(10L, 1L)).thenReturn(Optional.empty());
        var request = new MedicalInfoRequest(MedicalInfoType.DISEASE, "دیابت", null, false);

        var ex = assertThrows(ResponseStatusException.class, () -> service.update(1L, 10L, request));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void updateChangesOwnRecord() {
        MedicalInfo info = new MedicalInfo();
        info.setType(MedicalInfoType.DISEASE);
        info.setTitle("قدیمی");
        when(repository.findByIdAndPatientId(10L, 1L)).thenReturn(Optional.of(info));

        MedicalInfoResponse response = service.update(1L, 10L,
                new MedicalInfoRequest(MedicalInfoType.MEDICATION, "متفورمین", null, false));

        assertEquals(MedicalInfoType.MEDICATION, response.type());
        assertEquals("متفورمین", info.getTitle());
    }

    @Test
    void deleteRemovesOwnRecord() {
        MedicalInfo info = new MedicalInfo();
        when(repository.findByIdAndPatientId(5L, 1L)).thenReturn(Optional.of(info));

        service.delete(1L, 5L);

        verify(repository).delete(info);
    }
}

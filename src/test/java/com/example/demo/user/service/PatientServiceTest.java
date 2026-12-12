package com.example.demo.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.common.BusinessException;
import com.example.demo.entity.Patient;
import com.example.demo.entity.User;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.PatientProfileRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class PatientServiceTest {

    private PatientRepository patients;
    private UserRepository users;
    private PatientService service;

    private User user;
    private Patient patient;

    @BeforeEach
    void setUp() {
        patients = mock(PatientRepository.class);
        users = mock(UserRepository.class);
        service = new PatientService(patients, users);

        user = TestData.user(10L, "علی", "احمدی", "09120000001");
        patient = TestData.patient(1L, user);
        patient.setNationalCode("1234567890");
        when(patients.findByUserId(10L)).thenReturn(Optional.of(patient));
    }

    private PatientProfileRequest request(String nationalCode) {
        PatientProfileRequest r = new PatientProfileRequest();
        r.setFirstName("رضا");
        r.setLastName("کریمی");
        r.setNationalCode(nationalCode);
        r.setPhone("09129999999");
        return r;
    }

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
}
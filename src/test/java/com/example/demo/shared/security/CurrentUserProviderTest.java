package com.example.demo.shared.security;

import com.example.demo.TestData;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Secretary;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.SecretaryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** NFR-03: شناسه‌ی کاربر و نقش‌ها باید فقط از احراز هویت معتبر خوانده شوند. */
class CurrentUserProviderTest {

    private final PatientRepository patients = mock(PatientRepository.class);
    private final DoctorRepository doctors = mock(DoctorRepository.class);
    private final SecretaryRepository secretaries = mock(SecretaryRepository.class);
    private final CurrentUserProvider provider = new CurrentUserProvider(patients, doctors, secretaries);

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String name) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(name, null,
                        List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))));
    }

    private static void assertStatus(HttpStatus expected, Executable call) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, call);
        assertEquals(expected, ex.getStatusCode());
    }

    @Test
    void currentUserId_isReadFromAuthenticatedName() {
        authenticateAs("5");
        assertEquals(5L, provider.currentUserId());
    }

    @Test
    void noAuthentication_isUnauthorized() {
        assertStatus(HttpStatus.UNAUTHORIZED, provider::currentUserId);
    }

    @Test
    void anonymousAuthentication_isUnauthorized() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));
        assertStatus(HttpStatus.UNAUTHORIZED, provider::currentUserId);
    }

    @Test
    void nonNumericName_isUnauthorized() {
        authenticateAs("abc");
        assertStatus(HttpStatus.UNAUTHORIZED, provider::currentUserId);
    }

    @Test
    void currentPatientId_forPatient_returnsProfileId() {
        authenticateAs("5");
        when(patients.findByUserId(5L)).thenReturn(Optional.of(
                TestData.patient(20L, TestData.user(5L, "رضا", "محمدی", "09130000021"))));
        assertEquals(20L, provider.currentPatientId());
    }

    @Test
    void currentPatientId_forNonPatient_isForbidden() {
        authenticateAs("5");
        when(patients.findByUserId(5L)).thenReturn(Optional.empty());
        assertStatus(HttpStatus.FORBIDDEN, provider::currentPatientId);
    }

    @Test
    void currentDoctorId_forApprovedDoctor_returnsProfileId() {
        authenticateAs("5");
        Doctor doctor = TestData.doctor(10L, TestData.user(5L, "علی", "رحیمی", "09130000001"), "قلب");
        when(doctors.findByUserId(5L)).thenReturn(Optional.of(doctor));
        assertEquals(10L, provider.currentDoctorId());
    }

    @Test
    void currentDoctorId_forPendingDoctor_isForbidden() {
        authenticateAs("5");
        Doctor doctor = TestData.doctor(10L, TestData.user(5L, "علی", "رحیمی", "09130000001"), "قلب");
        doctor.setApprovalStatus(ApprovalStatus.PENDING);
        when(doctors.findByUserId(5L)).thenReturn(Optional.of(doctor));
        assertStatus(HttpStatus.FORBIDDEN, provider::currentDoctorId);
    }

    @Test
    void currentDoctorId_forNonDoctor_isForbidden() {
        authenticateAs("5");
        when(doctors.findByUserId(5L)).thenReturn(Optional.empty());
        assertStatus(HttpStatus.FORBIDDEN, provider::currentDoctorId);
    }

    @Test
    void currentSecretaryDoctorId_forApprovedDoctor_returnsDoctorId() {
        authenticateAs("5");
        Doctor doctor = TestData.doctor(10L, TestData.user(1L, "علی", "رحیمی", "09130000001"), "قلب");
        Secretary secretary = new Secretary();
        secretary.setDoctor(doctor);
        when(secretaries.findByUserId(5L)).thenReturn(Optional.of(secretary));
        when(doctors.findById(10L)).thenReturn(Optional.of(doctor));
        assertEquals(10L, provider.currentSecretaryDoctorId());
    }

    @Test
    void currentSecretaryDoctorId_whenDoctorNotApproved_isForbidden() {
        authenticateAs("5");
        Doctor doctor = TestData.doctor(10L, TestData.user(1L, "علی", "رحیمی", "09130000001"), "قلب");
        doctor.setApprovalStatus(ApprovalStatus.INACTIVE);
        Secretary secretary = new Secretary();
        secretary.setDoctor(doctor);
        when(secretaries.findByUserId(5L)).thenReturn(Optional.of(secretary));
        when(doctors.findById(10L)).thenReturn(Optional.of(doctor));
        assertStatus(HttpStatus.FORBIDDEN, provider::currentSecretaryDoctorId);
    }

    @Test
    void currentSecretaryDoctorId_whenDoctorRowMissing_isForbidden() {
        authenticateAs("5");
        Doctor doctor = TestData.doctor(10L, TestData.user(1L, "علی", "رحیمی", "09130000001"), "قلب");
        Secretary secretary = new Secretary();
        secretary.setDoctor(doctor);
        when(secretaries.findByUserId(5L)).thenReturn(Optional.of(secretary));
        when(doctors.findById(10L)).thenReturn(Optional.empty());
        assertStatus(HttpStatus.FORBIDDEN, provider::currentSecretaryDoctorId);
    }

    @Test
    void currentSecretaryDoctorId_forNonSecretary_isForbidden() {
        authenticateAs("5");
        when(secretaries.findByUserId(5L)).thenReturn(Optional.empty());
        assertStatus(HttpStatus.FORBIDDEN, provider::currentSecretaryDoctorId);
    }

    private Doctor approvedDoctor() {
        return TestData.doctor(10L, TestData.user(1L, "علی", "رحیمی", "09130000001"), "قلب");
    }

    private void secretaryOf(Doctor doctor) {
        Secretary secretary = new Secretary();
        secretary.setDoctor(doctor);
        when(doctors.findByUserId(5L)).thenReturn(Optional.empty());
        when(secretaries.findByUserId(5L)).thenReturn(Optional.of(secretary));
        if (doctor != null) {
            when(doctors.findById(doctor.getId())).thenReturn(Optional.of(doctor));
        }
    }

    @Test
    void currentStaffDoctorId_forApprovedDoctor_returnsOwnId() {
        authenticateAs("5");
        when(doctors.findByUserId(5L)).thenReturn(Optional.of(approvedDoctor()));
        assertEquals(10L, provider.currentStaffDoctorId());
        verifyNoInteractions(secretaries);
    }

    @Test
    void currentStaffDoctorId_forPendingDoctor_isForbidden() {
        authenticateAs("5");
        Doctor doctor = approvedDoctor();
        doctor.setApprovalStatus(ApprovalStatus.PENDING);
        when(doctors.findByUserId(5L)).thenReturn(Optional.of(doctor));
        assertStatus(HttpStatus.FORBIDDEN, provider::currentStaffDoctorId);
    }

    @Test
    void currentStaffDoctorId_forSecretary_returnsHerDoctorsId() {
        authenticateAs("5");
        secretaryOf(approvedDoctor());
        assertEquals(10L, provider.currentStaffDoctorId());
    }

    @Test
    void currentStaffDoctorId_forSecretaryOfUnapprovedDoctor_isForbidden() {
        authenticateAs("5");
        Doctor doctor = approvedDoctor();
        doctor.setApprovalStatus(ApprovalStatus.INACTIVE);
        secretaryOf(doctor);
        assertStatus(HttpStatus.FORBIDDEN, provider::currentStaffDoctorId);
    }

    @Test
    void currentStaffDoctorId_forSecretaryWithoutDoctor_isForbidden() {
        authenticateAs("5");
        secretaryOf(null);
        assertStatus(HttpStatus.FORBIDDEN, provider::currentStaffDoctorId);
    }

    @Test
    void currentStaffDoctorId_forOtherUser_isForbidden() {
        authenticateAs("5");
        when(doctors.findByUserId(5L)).thenReturn(Optional.empty());
        when(secretaries.findByUserId(5L)).thenReturn(Optional.empty());
        assertStatus(HttpStatus.FORBIDDEN, provider::currentStaffDoctorId);
    }
}

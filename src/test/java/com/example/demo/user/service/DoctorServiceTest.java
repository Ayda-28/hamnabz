package com.example.demo.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.demo.common.BusinessException;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.entity.enums.RoleName;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import com.example.demo.user.dto.DoctorRegisterRequest;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

class DoctorServiceTest {

    private UserRepository users;
    private DoctorRepository doctors;
    private PasswordEncoder encoder;
    private DoctorService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        doctors = mock(DoctorRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new DoctorService(users, doctors, encoder);

        when(encoder.encode(any())).thenReturn("hashed");
        when(users.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
    }

    private DoctorRegisterRequest validRequest() {
        DoctorRegisterRequest r = new DoctorRegisterRequest();
        r.username = "dr.rezaei";
        r.password = "Password123";
        r.firstName = "سارا";
        r.lastName = "رضایی";
        r.phone = "09123456789";
        r.medicalLicenseNo = "12345";
        r.specialty = "قلب و عروق";
        r.clinicName = "مطب قلب";
        r.clinicAddress = "اصفهان";
        r.education = "فوق تخصص";
        r.experienceYears = 10;
        return r;
    }

    private BusinessException registerFailure(Consumer<DoctorRegisterRequest> mutation) {
        DoctorRegisterRequest r = validRequest();
        mutation.accept(r);
        return assertThrows(BusinessException.class, () -> service.registerDoctor(r));
    }

    @Test
    void registerDoctorCreatesPendingDoctorWithHashedPassword() {
        String message = service.registerDoctor(validRequest());

        assertTrue(message.contains("در انتظار تأیید"));
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(users).save(userCaptor.capture());
        assertEquals(RoleName.DOCTOR, userCaptor.getValue().getRole());
        assertEquals("hashed", userCaptor.getValue().getPasswordHash());

        ArgumentCaptor<Doctor> doctorCaptor = ArgumentCaptor.forClass(Doctor.class);
        verify(doctors).save(doctorCaptor.capture());
        assertEquals(ApprovalStatus.PENDING, doctorCaptor.getValue().getApprovalStatus());
        assertEquals("12345", doctorCaptor.getValue().getMedicalLicenseNo());
    }

    @Test
    void blankRequiredFieldIsBadRequest() {
        var ex = registerFailure(r -> r.clinicName = "  ");
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(users, never()).save(any());
    }

    @Test
    void nullExperienceIsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, registerFailure(r -> r.experienceYears = null).getStatus());
    }

    @Test
    void experienceOutOfRangeIsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, registerFailure(r -> r.experienceYears = 81).getStatus());
        assertEquals(HttpStatus.BAD_REQUEST, registerFailure(r -> r.experienceYears = -1).getStatus());
    }

    @Test
    void shortPasswordIsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, registerFailure(r -> r.password = "1234567").getStatus());
    }

    @Test
    void invalidPhoneFormatIsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, registerFailure(r -> r.phone = "12345").getStatus());
    }

    @Test
    void duplicatePhoneIsConflict() {
        when(users.existsByPhone("09123456789")).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, registerFailure(r -> { }).getStatus());
        verify(doctors, never()).save(any());
    }

    @Test
    void duplicateUsernameIsConflict() {
        when(users.existsByUsername("dr.rezaei")).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, registerFailure(r -> { }).getStatus());
    }

    @Test
    void duplicateLicenseNumberIsConflict() {
        when(doctors.existsByMedicalLicenseNo("12345")).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, registerFailure(r -> { }).getStatus());
    }

    @Test
    void getApprovedDoctorsFiltersByApprovedStatus() {
        Doctor d = new Doctor();
        when(doctors.findByApprovalStatus(ApprovalStatus.APPROVED)).thenReturn(List.of(d));

        assertEquals(List.of(d), service.getApprovedDoctors());
    }

    @Test
    void searchApprovedDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Doctor> page = new PageImpl<>(List.of(new Doctor()));
        when(doctors.searchApproved("قلب", pageable)).thenReturn(page);

        assertSame(page, service.searchApproved("قلب", pageable));
    }

    @Test
    void updateProfileOfUnknownDoctorIsNotFound() {
        when(doctors.findByUserId(5L)).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class,
                () -> service.updateProfile(5L, new DoctorProfileUpdateRequest()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
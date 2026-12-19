package com.example.demo.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.user.dto.DoctorProfileUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

class DoctorServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private DoctorService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new DoctorService(userRepository, doctorRepository, passwordEncoder);
    }

    @Test
    void searchApprovedDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Doctor> page = new PageImpl<>(List.of(new Doctor()));
        String query = "قلب";
        String city = "اصفهان";

        when(doctorRepository.searchApproved(query, city, pageable)).thenReturn(page);

        assertSame(page, service.searchApproved(query, city, pageable));
    }

    @Test
    void updateProfileOfUnknownDoctorIsNotFound() {
        when(doctorRepository.findByUserId(5L)).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class,
                () -> service.updateProfile(5L, new DoctorProfileUpdateRequest()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void getByUserId_returnsDoctorOrNotFound() {
        Doctor doctor = new Doctor();
        when(doctorRepository.findByUserId(5L)).thenReturn(Optional.of(doctor));
        when(doctorRepository.findByUserId(6L)).thenReturn(Optional.empty());

        assertSame(doctor, service.getByUserId(5L));
        var ex = assertThrows(BusinessException.class, () -> service.getByUserId(6L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}

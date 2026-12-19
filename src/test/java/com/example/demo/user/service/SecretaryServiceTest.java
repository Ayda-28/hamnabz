package com.example.demo.user.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Secretary;
import com.example.demo.user.User;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.user.RoleName;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.SecretaryRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.user.dto.SecretaryCreateRequest;
import com.example.demo.user.dto.SecretaryView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

class SecretaryServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private SecretaryRepository secretaryRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuditLogService auditLogService;

    private SecretaryService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new SecretaryService(userRepository, doctorRepository, secretaryRepository, passwordEncoder, auditLogService);
    }

    @Test
    void createSecretary_ShouldCreateAndReturnView() {
        Long doctorUserId = 1L;
        Long actorUserId = 1L;
        SecretaryCreateRequest request = new SecretaryCreateRequest();
        request.firstName = "مینا";
        request.lastName = "کریمی";
        request.username = "mina.secretary";
        request.password = "Mina@12345";

        Doctor doctor = new Doctor();
        doctor.setId(10L);
        doctor.setApprovalStatus(ApprovalStatus.APPROVED);

        User user = new User();
        user.setId(20L);
        user.setUsername(request.username);
        user.setFirstName(request.firstName);
        user.setLastName(request.lastName);
        user.setRole(RoleName.SECRETARY);
        user.setActive(true);

        Secretary secretary = new Secretary();
        secretary.setId(30L);
        secretary.setUser(user);
        secretary.setDoctor(doctor);

        when(userRepository.existsByUsername(request.username)).thenReturn(false);
        when(doctorRepository.findByUserId(doctorUserId)).thenReturn(Optional.of(doctor));
        when(passwordEncoder.encode(request.password)).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(secretaryRepository.save(any(Secretary.class))).thenReturn(secretary);

        SecretaryView result = service.createSecretary(doctorUserId, actorUserId, request);

        assertNotNull(result);
        assertEquals("مینا کریمی", result.fullName());
        assertEquals("mina.secretary", result.username());
        assertTrue(result.active());
    }

    @Test
    void createSecretary_WithDuplicateUsername_ShouldThrow() {
        SecretaryCreateRequest request = new SecretaryCreateRequest();
        request.username = "existing.user";
        request.password = "Pass@12345";

        when(userRepository.existsByUsername(request.username)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () ->
                service.createSecretary(1L, 1L, request));
    }

    @Test
    void getSecretariesForDoctor_ShouldReturnList() {
        Long doctorId = 10L;
        Secretary secretary = new Secretary();
        secretary.setId(30L);
        User user = new User();
        user.setFirstName("مینا");
        user.setLastName("کریمی");
        user.setUsername("mina.secretary");
        user.setActive(true);
        secretary.setUser(user);

        when(secretaryRepository.findByDoctorId(doctorId)).thenReturn(List.of(secretary));

        List<SecretaryView> result = service.getSecretariesForDoctor(doctorId);

        assertEquals(1, result.size());
        assertEquals("mina.secretary", result.get(0).username());
    }

    private Secretary secretaryOf(Long secretaryId, Long doctorId, boolean userActive) {
        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        User user = new User();
        user.setId(20L);
        user.setActive(userActive);
        Secretary secretary = new Secretary();
        secretary.setId(secretaryId);
        secretary.setDoctor(doctor);
        secretary.setUser(user);
        return secretary;
    }

    @Test
    void setSecretaryActive_Deactivate_SetsUserInactiveAndAudits() {
        Secretary secretary = secretaryOf(30L, 10L, true);
        when(secretaryRepository.findById(30L)).thenReturn(Optional.of(secretary));

        service.setSecretaryActive(30L, 10L, 1L, false);

        assertFalse(secretary.getUser().isActive());
        verify(userRepository).save(secretary.getUser());
        verify(auditLogService).log(eq(1L), isNull(), eq("DEACTIVATE_SECRETARY"),
                eq("secretary"), eq(30L), anyString());
    }

    @Test
    void setSecretaryActive_Activate_SetsUserActiveAndAudits() {
        Secretary secretary = secretaryOf(30L, 10L, false);
        when(secretaryRepository.findById(30L)).thenReturn(Optional.of(secretary));

        service.setSecretaryActive(30L, 10L, 1L, true);

        assertTrue(secretary.getUser().isActive());
        verify(auditLogService).log(eq(1L), isNull(), eq("ACTIVATE_SECRETARY"),
                eq("secretary"), eq(30L), anyString());
    }

    @Test
    void setSecretaryActive_WhenAlreadyInRequestedState_DoesNothing() {
        Secretary secretary = secretaryOf(30L, 10L, false);
        when(secretaryRepository.findById(30L)).thenReturn(Optional.of(secretary));

        service.setSecretaryActive(30L, 10L, 1L, false);

        verify(userRepository, never()).save(any());
        verifyNoInteractions(auditLogService);
    }

    @Test
    void setSecretaryActive_WhenNotOwner_ShouldBeForbidden() {
        Secretary secretary = secretaryOf(30L, 99L, true);
        when(secretaryRepository.findById(30L)).thenReturn(Optional.of(secretary));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                service.setSecretaryActive(30L, 10L, 1L, false));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertTrue(secretary.getUser().isActive());
    }

    @Test
    void setSecretaryActive_WhenNotFound_ShouldBeNotFound() {
        when(secretaryRepository.findById(30L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                service.setSecretaryActive(30L, 10L, 1L, false));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void createSecretary_WhenDoctorNotApproved_ShouldBeForbidden() {
        SecretaryCreateRequest request = new SecretaryCreateRequest();
        request.firstName = "نیلوفر";
        request.lastName = "احمدی";
        request.username = "new.secretary";
        request.password = "Pass@12345";

        Doctor doctor = new Doctor();
        doctor.setId(10L);
        doctor.setApprovalStatus(ApprovalStatus.PENDING);

        when(userRepository.existsByUsername(request.username)).thenReturn(false);
        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.of(doctor));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                service.createSecretary(1L, 1L, request));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }
}
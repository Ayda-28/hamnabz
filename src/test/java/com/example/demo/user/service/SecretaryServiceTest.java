package com.example.demo.user.service;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.Secretary;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.entity.enums.RoleName;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.SecretaryRepository;
import com.example.demo.repository.UserRepository;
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

    @Test
    void unlinkSecretary_WhenNotOwner_ShouldThrow() {
        Long secretaryId = 30L;
        Long doctorId = 10L;
        Doctor otherDoctor = new Doctor();
        otherDoctor.setId(99L);

        Secretary secretary = new Secretary();
        secretary.setId(secretaryId);
        secretary.setDoctor(otherDoctor);

        when(secretaryRepository.findById(secretaryId)).thenReturn(Optional.of(secretary));

        assertThrows(ResponseStatusException.class, () ->
                service.unlinkSecretary(secretaryId, doctorId, 1L));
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
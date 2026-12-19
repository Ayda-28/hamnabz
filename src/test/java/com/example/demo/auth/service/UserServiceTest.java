package com.example.demo.auth.service;

import com.example.demo.record.service.ConsentService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.user.domain.Secretary;
import com.example.demo.user.User;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.user.RoleName;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.SecretaryRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.auth.security.JwtService;
import com.example.demo.auth.dto.LoginRequest;
import com.example.demo.user.dto.RegisterRequest;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {

    private UserRepository users;
    private PatientRepository patients;
    private DoctorRepository doctors;
    private SecretaryRepository secretaries;
    private ConsentService consentService;
    private PasswordEncoder encoder;
    private JwtService jwtService;
    private UserService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        patients = mock(PatientRepository.class);
        doctors = mock(DoctorRepository.class);
        secretaries = mock(SecretaryRepository.class);
        consentService = mock(ConsentService.class);
        encoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        service = new UserService(users, patients, doctors, secretaries, consentService, encoder, jwtService);

        when(encoder.encode(any())).thenReturn("hashed");
        when(users.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
        when(patients.save(any(Patient.class))).thenAnswer(i -> {
            Patient p = i.getArgument(0);
            p.setId(5L);
            return p;
        });
        when(jwtService.generateToken(anyLong(), any())).thenReturn("jwt-token");
    }

    // ---------------- ثبت‌نام بیمار (FR-01، FR-02)

    private RegisterRequest registerRequest() {
        RegisterRequest r = new RegisterRequest();
        r.setPhone("09120000001");
        r.setNationalCode("1234567890");
        r.setFirstName("علی");
        r.setLastName("احمدی");
        r.setPassword("Password123");
        r.setConsentAccepted(true);
        return r;
    }

    @Test
    void registerPatientCreatesUserPatientAndConsent() {
        String message = service.registerPatient(registerRequest());

        assertEquals("ثبت‌نام بیمار با موفقیت انجام شد", message);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(users).save(userCaptor.capture());
        assertEquals(RoleName.PATIENT, userCaptor.getValue().getRole());
        assertEquals("hashed", userCaptor.getValue().getPasswordHash());
        assertTrue(userCaptor.getValue().isActive());

        ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
        verify(patients).save(patientCaptor.capture());
        assertEquals("1234567890", patientCaptor.getValue().getNationalCode());

        verify(consentService).accept(5L);
    }

    @Test
    void registerPatientWithoutPhoneAndNationalCodeSkipsDuplicateChecks() {
        RegisterRequest r = registerRequest();
        r.setPhone(null);
        r.setNationalCode(null);

        service.registerPatient(r);

        verify(users, never()).existsByPhone(any());
        verify(patients, never()).existsByNationalCode(any());
        verify(consentService).accept(5L);
    }

    @Test
    void registerPatientWithoutConsentIsBadRequestAndCreatesNothing() {
        RegisterRequest r = registerRequest();
        r.setConsentAccepted(false);

        var ex = assertThrows(BusinessException.class, () -> service.registerPatient(r));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(users, never()).save(any());
        verify(patients, never()).save(any());
        verifyNoInteractions(consentService);
    }

    @Test
    void registerPatientWithDuplicatePhoneIsConflict() {
        when(users.existsByPhone("09120000001")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> service.registerPatient(registerRequest()));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(users, never()).save(any());
        verifyNoInteractions(consentService);
    }

    @Test
    void registerPatientWithDuplicateNationalCodeIsConflict() {
        when(patients.existsByNationalCode("1234567890")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> service.registerPatient(registerRequest()));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(users, never()).save(any());
        verifyNoInteractions(consentService);
    }

    // ---------------- ورود (FR-03)

    private User loginUser(RoleName role) {
        User u = TestData.user(1L, "علی", "احمدی", "09120000001");
        u.setUsername("ali");
        u.setPasswordHash("hash");
        u.setRole(role);
        u.setActive(true);
        return u;
    }

    private LoginRequest loginRequest(String username, String password) {
        LoginRequest r = new LoginRequest();
        r.setUsername(username);
        r.setPassword(password);
        return r;
    }

    @Test
    void loginByUsernameReturnsTokenForPatient() {
        User u = loginUser(RoleName.PATIENT);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(patients.findByUserId(1L)).thenReturn(Optional.of(TestData.patient(8L, u)));

        assertNotNull(service.login(loginRequest("ali", "secret")));

        verify(patients).findByUserId(1L);
        verify(jwtService).generateToken(anyLong(), any());
    }

    @Test
    void loginByPhoneWorks() {
        User u = loginUser(RoleName.PATIENT);
        when(users.findByUsername("09120000001")).thenReturn(Optional.empty());
        when(users.findByPhone("09120000001")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);

        assertNotNull(service.login(loginRequest("09120000001", "secret")));
    }

    @Test
    void loginByNationalCodeWorks() {
        User u = loginUser(RoleName.PATIENT);
        when(users.findByUsername("1234567890")).thenReturn(Optional.empty());
        when(users.findByPhone("1234567890")).thenReturn(Optional.empty());
        when(patients.findByNationalCode("1234567890")).thenReturn(Optional.of(TestData.patient(8L, u)));
        when(encoder.matches("secret", "hash")).thenReturn(true);

        assertNotNull(service.login(loginRequest("1234567890", "secret")));
    }

    @Test
    void loginWithUnknownIdentifierIsUnauthorized() {
        when(users.findByUsername("nobody")).thenReturn(Optional.empty());
        when(users.findByPhone("nobody")).thenReturn(Optional.empty());
        when(patients.findByNationalCode("nobody")).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class, () -> service.login(loginRequest("nobody", "x")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        verifyNoInteractions(jwtService);
    }

    @Test
    void loginWithWrongPasswordIsUnauthorized() {
        User u = loginUser(RoleName.PATIENT);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("wrong", "hash")).thenReturn(false);

        var ex = assertThrows(BusinessException.class, () -> service.login(loginRequest("ali", "wrong")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        verifyNoInteractions(jwtService);
    }

    @Test
    void loginWithInactiveUserIsForbidden() {
        User u = loginUser(RoleName.PATIENT);
        u.setActive(false);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> service.login(loginRequest("ali", "secret")));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verifyNoInteractions(jwtService);
    }

    @Test
    void loginWithSoftDeletedUserIsForbidden() {
        User u = loginUser(RoleName.PATIENT);
        u.setDeletedAt(LocalDateTime.now().minusDays(1));
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> service.login(loginRequest("ali", "secret")));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    @Test
    void approvedDoctorCanLogin() {
        User u = loginUser(RoleName.DOCTOR);
        Doctor d = TestData.doctor(7L, u, "قلب");
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(doctors.findByUserId(1L)).thenReturn(Optional.of(d));

        assertNotNull(service.login(loginRequest("ali", "secret")));

        verify(doctors).findByUserId(1L);
    }

    @Test
    void pendingDoctorCanLoginToSeeStatus() {
        User u = loginUser(RoleName.DOCTOR);
        Doctor d = TestData.doctor(7L, u, "قلب");
        d.setApprovalStatus(ApprovalStatus.PENDING);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(doctors.findByUserId(1L)).thenReturn(Optional.of(d));

        assertNotNull(service.login(loginRequest("ali", "secret")));
    }

    @Test
    void rejectedDoctorCanLoginToSeeReason() {
        User u = loginUser(RoleName.DOCTOR);
        Doctor d = TestData.doctor(7L, u, "قلب");
        d.setApprovalStatus(ApprovalStatus.REJECTED);
        d.setRejectionReason("مدارک ناقص");
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(doctors.findByUserId(1L)).thenReturn(Optional.of(d));

        assertNotNull(service.login(loginRequest("ali", "secret")));
    }

    @Test
    void inactiveDoctorCannotLogin() {
        User u = loginUser(RoleName.DOCTOR);
        Doctor d = TestData.doctor(7L, u, "قلب");
        d.setApprovalStatus(ApprovalStatus.INACTIVE);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(doctors.findByUserId(1L)).thenReturn(Optional.of(d));

        var ex = assertThrows(BusinessException.class, () -> service.login(loginRequest("ali", "secret")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        assertEquals("حساب پزشکی شما توسط مدیر غیرفعال شده است", ex.getMessage());
    }

    @Test
    void doctorUserWithoutDoctorRowStillGetsToken() {
        User u = loginUser(RoleName.DOCTOR);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(doctors.findByUserId(1L)).thenReturn(Optional.empty());

        assertNotNull(service.login(loginRequest("ali", "secret")));
    }

    @Test
    void secretaryLoginUsesLinkedDoctor() {
        User u = loginUser(RoleName.SECRETARY);
        Doctor d = TestData.doctor(7L, TestData.user(70L, "سارا", "رضایی", "09120000007"), "قلب");
        Secretary s = new Secretary();
        s.setUser(u);
        s.setDoctor(d);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(secretaries.findByUserId(1L)).thenReturn(Optional.of(s));

        assertNotNull(service.login(loginRequest("ali", "secret")));

        verify(secretaries).findByUserId(1L);
    }

    @Test
    void secretaryWithoutLinkStillGetsToken() {
        User u = loginUser(RoleName.SECRETARY);
        when(users.findByUsername("ali")).thenReturn(Optional.of(u));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(secretaries.findByUserId(1L)).thenReturn(Optional.empty());

        assertNotNull(service.login(loginRequest("ali", "secret")));
    }
}
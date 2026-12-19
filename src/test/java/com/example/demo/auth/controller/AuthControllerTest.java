package com.example.demo.auth.controller;

import com.example.demo.shared.security.RestAuthenticationEntryPoint;
import com.example.demo.shared.security.SecurityConfiguration;
import com.example.demo.user.User;
import com.example.demo.user.RoleName;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.SecretaryRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.auth.security.CustomUserDetailsService;
import com.example.demo.auth.security.JwtService;
import com.example.demo.user.service.DoctorService;
import com.example.demo.auth.service.UserService;
import com.example.demo.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Secretary;

@WebMvcTest(AuthController.class)
@Import({SecurityConfiguration.class, RestAuthenticationEntryPoint.class, AuthService.class}) // استفاده از نسخه واقعی EntryPoint
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private DoctorRepository doctorRepository;
    @MockitoBean
    private SecretaryRepository secretaryRepository;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser
    void testGetMe_WithValidToken_ShouldReturnUserInfo() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("علی");
        user.setLastName("رضایی");
        user.setRole(RoleName.PATIENT);

        when(currentUserProvider.currentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("علی رضایی"))
                .andExpect(jsonPath("$.role").value("PATIENT"));
    }

    @Test
    void testGetMe_WithoutToken_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized()); // حالا باید 401 بشه
    }

    @Test
    @WithMockUser
    void testGetMe_WithInactiveUser_ShouldReturn401() throws Exception {
        when(currentUserProvider.currentUserId())
                .thenThrow(new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.UNAUTHORIZED, "Unauthorized"));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void testGetMe_ForDoctor_ShouldReturnDoctorId() throws Exception {
        User user = new User();
        user.setId(2L);
        user.setFirstName("Sara");
        user.setLastName("Rahimi");
        user.setRole(RoleName.DOCTOR);
        Doctor doctor = new Doctor();
        doctor.setId(7L);
        doctor.setUser(user);

        when(currentUserProvider.currentUserId()).thenReturn(2L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(doctorRepository.findByUserId(2L)).thenReturn(Optional.of(doctor));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.doctorId").value(7));
    }

    @Test
    @WithMockUser
    void testGetMe_ForSecretary_ShouldReturnHerDoctorsId() throws Exception {
        User doctorUser = new User();
        doctorUser.setId(2L);
        Doctor doctor = new Doctor();
        doctor.setId(7L);
        doctor.setUser(doctorUser);

        User user = new User();
        user.setId(4L);
        user.setFirstName("Zahra");
        user.setLastName("Karimi");
        user.setRole(RoleName.SECRETARY);
        Secretary secretary = new Secretary();
        secretary.setId(3L);
        secretary.setUser(user);
        secretary.setDoctor(doctor);

        when(currentUserProvider.currentUserId()).thenReturn(4L);
        when(userRepository.findById(4L)).thenReturn(Optional.of(user));
        when(secretaryRepository.findByUserId(4L)).thenReturn(Optional.of(secretary));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("SECRETARY"))
                .andExpect(jsonPath("$.doctorId").value(7));
    }
}

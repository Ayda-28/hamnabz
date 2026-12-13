/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.controller;

/**
 *
 * @author Parand
 */
import com.example.demo.config.RestAuthenticationEntryPoint;
import com.example.demo.config.SecurityConfiguration;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.RoleName;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.SecretaryRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.CurrentUserProvider;
import com.example.demo.security.CustomUserDetailsService;
import com.example.demo.security.JwtService;
import com.example.demo.user.service.DoctorService;
import com.example.demo.user.service.UserService;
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

@WebMvcTest(AuthController.class)
@Import({SecurityConfiguration.class, RestAuthenticationEntryPoint.class}) // استفاده از نسخه واقعی EntryPoint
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
}
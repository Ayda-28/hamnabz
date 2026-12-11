package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserProvider;
import com.example.demo.security.CurrentUserService;
import com.example.demo.security.CustomUserDetailsService;
import com.example.demo.security.JwtService;
import com.example.demo.user.dto.PatientProfileResponse;
import com.example.demo.user.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientProfileController.class)
class PatientProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    // Required only because the security configuration loads these beans.
    @MockitoBean
    private CurrentUserService currentUserService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "PATIENT")
    void testGetMyProfile_ShouldReturnProfile() throws Exception {
        when(currentUserProvider.currentUserId()).thenReturn(1L);
        when(patientService.getProfile(1L)).thenReturn(
                new PatientProfileResponse(10L, "مبینا", "محمدی", "1234567890", "09123456789"));

        mockMvc.perform(get("/api/patient/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("مبینا"))
                .andExpect(jsonPath("$.lastName").value("محمدی"))
                .andExpect(jsonPath("$.nationalCode").value("1234567890"))
                .andExpect(jsonPath("$.phone").value("09123456789"));
    }
}
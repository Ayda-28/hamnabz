/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.access.controller;

/**
 *
 * @author Parand
 */
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.auth.security.CustomUserDetailsService;
import com.example.demo.auth.security.JwtService;
import com.example.demo.user.dto.PatientProfileRequest;
import com.example.demo.user.dto.PatientProfileResponse;
import com.example.demo.access.service.AccessDoctorService;
import com.example.demo.access.service.AccessRevocationService;
import com.example.demo.user.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PatientAccessController.class)
class PatientAccessControllerTest {

    private static final String VALID_BODY =
            "{\"firstName\":\"Mobina\",\"lastName\":\"Mohammadi\","
          + "\"nationalCode\":\"1234567891\",\"phone\":\"09123456789\"}";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private PatientService patientService;
    @MockitoBean
    private AccessRevocationService revocationService;
    @MockitoBean
    private AccessDoctorService accessDoctorService;
    @MockitoBean
    private CurrentUserProvider currentUserProvider;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "PATIENT")
    void getProfile_returnsProfile() throws Exception {
        when(currentUserProvider.currentUserId()).thenReturn(1L);
        when(patientService.getProfile(1L)).thenReturn(
                new PatientProfileResponse(10L, "Mobina", "Mohammadi", "1234567891", "09123456789"));

        mockMvc.perform(get("/api/patients/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Mobina"))
                .andExpect(jsonPath("$.nationalCode").value("1234567891"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void putProfile_updatesAndReturnsProfile() throws Exception {
        when(currentUserProvider.currentUserId()).thenReturn(1L);
        when(patientService.updateProfile(eq(1L), any(PatientProfileRequest.class))).thenReturn(
                new PatientProfileResponse(10L, "Mobina", "Mohammadi", "1234567891", "09123456789"));

        mockMvc.perform(put("/api/patients/me").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Mohammadi"))
                .andExpect(jsonPath("$.phone").value("09123456789"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void putProfile_withInvalidPhone_isRejectedBeforeReachingTheService() throws Exception {
        String badBody = VALID_BODY.replace("09123456789", "12345");

        mockMvc.perform(put("/api/patients/me").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(badBody))
                .andExpect(status().isBadRequest());

        verify(patientService, never()).updateProfile(eq(1L), any(PatientProfileRequest.class));
    }
}
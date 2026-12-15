package com.example.demo.user.controller;

import com.example.demo.user.domain.Doctor;
import com.example.demo.user.User;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.shared.security.CustomUserDetailsService;
import com.example.demo.shared.security.JwtService;
import com.example.demo.user.service.DoctorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoctorMeController.class)
class DoctorMeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorRepository doctorRepository;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetMe_ShouldReturnDoctor() throws Exception {
        User user = new User();
        user.setId(1L);

        Doctor doctor = new Doctor();
        doctor.setId(10L);
        doctor.setUser(user);
        doctor.setSpecialty("قلب");
        doctor.setClinicName("مطب قلب");
        doctor.setApprovalStatus(ApprovalStatus.APPROVED);

        when(currentUserProvider.currentUserId()).thenReturn(1L);
        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.of(doctor));

        mockMvc.perform(get("/api/doctors/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialty").value("قلب"))
                .andExpect(jsonPath("$.clinicName").value("مطب قلب"));
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetMe_WhenDoctorNotFound_ShouldReturnError() throws Exception {
        when(currentUserProvider.currentUserId()).thenReturn(1L);
        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.empty());

        // نبود پروفایل پزشک: BusinessException با وضعیت 404.
        mockMvc.perform(get("/api/doctors/me"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testUpdateMe_ShouldReturnUpdatedDoctor() throws Exception {
        User user = new User();
        user.setId(1L);

        Doctor updatedDoctor = new Doctor();
        updatedDoctor.setId(10L);
        updatedDoctor.setUser(user);
        updatedDoctor.setSpecialty("مغز و اعصاب");
        updatedDoctor.setClinicName("مطب جدید");

        String requestBody = """
                {
                    "firstName": "علی",
                    "lastName": "رضایی",
                    "specialty": "مغز و اعصاب",
                    "clinicName": "مطب جدید",
                    "clinicAddress": "اصفهان",
                    "experienceYears": 15,
                    "education": "فوق تخصص"
                }
                """;

        when(currentUserProvider.currentDoctorId()).thenReturn(10L);
        when(currentUserProvider.currentUserId()).thenReturn(1L);
        when(doctorService.updateProfile(anyLong(), any())).thenReturn(updatedDoctor);

        mockMvc.perform(put("/api/doctors/me")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialty").value("مغز و اعصاب"))
                .andExpect(jsonPath("$.clinicName").value("مطب جدید"));
    }
}
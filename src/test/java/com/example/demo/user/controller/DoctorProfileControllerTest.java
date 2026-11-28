package com.example.demo.user.controller;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.security.CurrentUserService;
import com.example.demo.user.service.DoctorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoctorProfileController.class)
class DoctorProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorRepository doctorRepository;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private CurrentUserService currentUserService;

    @MockitoBean
    private com.example.demo.security.JwtService jwtService;

    @MockitoBean
    private com.example.demo.security.CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser
    void testGetMyProfile_ShouldReturnDoctor() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("علی");
        user.setLastName("رضایی");

        Doctor doctor = new Doctor();
        doctor.setId(10L);
        doctor.setUser(user);
        doctor.setSpecialty("قلب");
        doctor.setClinicName("مطب قلب");
        doctor.setClinicAddress("تهران");
        doctor.setExperienceYears((short) 10);
        doctor.setEducation("دکترای قلب");
        doctor.setApprovalStatus(ApprovalStatus.APPROVED);

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.of(doctor));

        mockMvc.perform(get("/api/doctors/me").with(user("doctor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialty").value("قلب"))
                .andExpect(jsonPath("$.clinicName").value("مطب قلب"))
                .andExpect(jsonPath("$.approvalStatus").value("APPROVED"));
    }

    @Test
    @WithMockUser
    void testUpdateMyProfile_ShouldReturnUpdatedDoctor() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("علی");
        user.setLastName("رضایی");

        Doctor updatedDoctor = new Doctor();
        updatedDoctor.setId(10L);
        updatedDoctor.setUser(user);
        updatedDoctor.setSpecialty("مغز و اعصاب");
        updatedDoctor.setClinicName("مطب جدید");
        updatedDoctor.setClinicAddress("اصفهان");
        updatedDoctor.setExperienceYears((short) 15);
        updatedDoctor.setEducation("فوق تخصص");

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

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(doctorService.updateProfile(eq(1L), any())).thenReturn(updatedDoctor);

        mockMvc.perform(put("/api/doctors/me")
                        .with(user("doctor"))
                        .with(csrf()) // این خط برای رد شدن از فیلتر امنیتی CSRF اضافه شد
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialty").value("مغز و اعصاب"))
                .andExpect(jsonPath("$.clinicName").value("مطب جدید"));
    }

    @Test
    @WithMockUser
    void testGetMyProfile_WhenDoctorNotFound_ShouldReturn400() throws Exception {
        User user = new User();
        user.setId(1L);

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/doctors/me").with(user("doctor")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("پزشک یافت نشد"));
    }
}
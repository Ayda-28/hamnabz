package com.example.demo.user.controller;

import com.example.demo.security.CurrentUserService;
import com.example.demo.user.entity.Patient;
import com.example.demo.user.entity.User;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientProfileController.class)
class PatientProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CurrentUserService currentUserService;

    @MockBean
    private com.example.demo.security.JwtService jwtService;

    @MockBean
    private com.example.demo.security.CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser // این خط اضافه شده است
    void testGetMyProfile_ShouldReturnProfile() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("مبینا");
        user.setLastName("محمدی");
        user.setPhone("09123456789");

        Patient patient = new Patient();
        patient.setId(10L);
        patient.setUser(user);
        patient.setNationalCode("1234567890");

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(patientRepository.findByUserId(1L)).thenReturn(Optional.of(patient));

        // استفاده از user("...") برای شبیه‌سازی کاربر لاگین‌شده
        mockMvc.perform(get("/api/patient/profile").with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("مبینا"))
                .andExpect(jsonPath("$.lastName").value("محمدی"))
                .andExpect(jsonPath("$.nationalCode").value("1234567890"))
                .andExpect(jsonPath("$.phone").value("09123456789"));
    }
}
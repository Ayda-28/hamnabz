package com.example.demo.shared.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.appointment.config.AppointmentRules;
import com.example.demo.shared.security.CustomUserDetailsService;
import com.example.demo.shared.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** NFR-24: GET /api/public/config مقدار cancelMinHours را از تنظیمات برمی‌گرداند. */
@WebMvcTest(PublicConfigController.class)
class PublicConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentRules rules;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser
    void returnsCancelMinHoursFromRules() throws Exception {
        org.mockito.Mockito.when(rules.getPatientCancelMinHours()).thenReturn(48L);

        mockMvc.perform(get("/api/public/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelMinHours").value(48));
    }
}

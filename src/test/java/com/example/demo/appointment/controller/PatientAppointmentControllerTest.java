package com.example.demo.appointment.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.service.AppointmentQueryService;
import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.shared.security.CustomUserDetailsService;
import com.example.demo.shared.security.JwtService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** NFR-14: فهرست نوبت‌های بیمار صفحه‌بندی می‌شود، بدنه فهرست می‌ماند و تعداد کل در هدر است. */
@WebMvcTest(PatientAppointmentController.class)
class PatientAppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentQueryService service;

    @MockitoBean
    private CurrentUserProvider currentUser;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private AppointmentView view(long id) {
        return new AppointmentView(id, LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusMinutes(15),
                7L, "سارا رضایی", 1L, "علی احمدی", "09120000001", "RESERVED");
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void listReturnsPlainArrayWithTotalCountHeader() throws Exception {
        when(currentUser.currentPatientId()).thenReturn(1L);
        when(service.myAppointments(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(view(1), view(2)), PageRequest.of(0, 20), 45));

        mockMvc.perform(get("/api/patients/me/appointments"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "45"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void defaultPageIsFirstWithSizeTwenty() throws Exception {
        when(currentUser.currentPatientId()).thenReturn(1L);
        when(service.myAppointments(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

        mockMvc.perform(get("/api/patients/me/appointments")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(service).myAppointments(eq(1L), captor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(0, captor.getValue().getPageNumber());
        org.junit.jupiter.api.Assertions.assertEquals(20, captor.getValue().getPageSize());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void pageAndSizeParametersAreUsedAndSizeIsCapped() throws Exception {
        when(currentUser.currentPatientId()).thenReturn(1L);
        when(service.myAppointments(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(2, 5), 0));

        mockMvc.perform(get("/api/patients/me/appointments").param("page", "2").param("size", "5"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/patients/me/appointments").param("size", "100000"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(service, org.mockito.Mockito.times(2)).myAppointments(eq(1L), captor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(2, captor.getAllValues().get(0).getPageNumber());
        org.junit.jupiter.api.Assertions.assertEquals(5, captor.getAllValues().get(0).getPageSize());
        org.junit.jupiter.api.Assertions.assertEquals(100, captor.getAllValues().get(1).getPageSize());
    }
}

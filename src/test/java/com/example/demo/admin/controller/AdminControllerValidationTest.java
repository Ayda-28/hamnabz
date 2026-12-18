package com.example.demo.admin.controller;

import com.example.demo.shared.exception.GlobalExceptionHandler;
import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.admin.service.AdminService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminControllerValidationTest {

    @Test
    void reviewWithoutApproveIsRejectedBeforeReachingTheService() throws Exception {
        AdminService adminService = mock(AdminService.class);
        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new AdminController(adminService, mock(CurrentUserProvider.class)))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // Without @Valid this body would silently reject the doctor.
        mvc.perform(post("/api/admin/doctors/1/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rejectionReason\":\"incomplete\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminService);
    }
}
package com.example.demo.config;

import com.example.demo.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void validation_returns400WithFieldMessage() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(new FieldError("object", "username", "نباید خالی باشد")));
        when(exception.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<?> response = handler.handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("نباید خالی باشد", ((Map<?, ?>) response.getBody()).get("error"));
    }

    @Test
    void businessException_returns400WithOwnMessage() {
        ResponseEntity<?> response = handler.handleBusiness(new BusinessException("این زمان قبلاً رزرو شده است"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("این زمان قبلاً رزرو شده است", ((Map<?, ?>) response.getBody()).get("error"));
    }

    @Test
    void unexpectedRuntimeException_returns500WithoutInternalDetails() {
        ResponseEntity<?> response = handler.handleUnexpected(new RuntimeException("secret internal detail"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(GlobalExceptionHandler.GENERIC_MESSAGE, ((Map<?, ?>) response.getBody()).get("error"));
    }

    /** کنترلر ساختگی که خطای دیتابیس مشابه تریگر V7 را پرتاب می‌کند. */
    @RestController
    static class ThrowingController {
        @GetMapping("/test/db-error")
        void dbError() {
            throw new UncategorizedSQLException("update audit_logs", "update audit_logs set details = 'x'",
                    new SQLException("audit_logs is append-only: UPDATE is not allowed", "45000", 1644));
        }
    }

    @Test
    void databaseError_doesNotLeakToHttpResponse() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(handler)
                .build();

        mvc.perform(get("/test/db-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value(GlobalExceptionHandler.GENERIC_MESSAGE))
                .andExpect(content().string(not(containsString("append-only"))))
                .andExpect(content().string(not(containsString("audit_logs"))))
                .andExpect(content().string(not(containsString("45000"))))
                .andExpect(content().string(not(containsString("SQL"))));
    }
}
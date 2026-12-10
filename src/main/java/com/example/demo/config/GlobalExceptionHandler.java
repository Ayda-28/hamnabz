package com.example.demo.config;

import com.example.demo.common.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    static final String GENERIC_MESSAGE = "خطایی در سامانه رخ داد. لطفاً بعداً دوباره تلاش کنید.";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("ورودی نامعتبر است");
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }

    /** خطاهای قابل نمایش: پیام فارسی به کاربر می‌رسد. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> handleBusiness(BusinessException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleResponseStatusException(ResponseStatusException e) {
        String msg = e.getReason() != null ? e.getReason() : GENERIC_MESSAGE;
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", msg));
    }

    /** خطای دیتابیس (از جمله تریگرهای audit_logs): پیام خام هرگز به کلاینت نمی‌رسد. */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<?> handleDataAccess(DataAccessException e) {
        log.error("Database error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", GENERIC_MESSAGE));
    }

    /** هر خطای پیش‌بینی‌نشده‌ی دیگر. */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleUnexpected(RuntimeException e) {
        log.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", GENERIC_MESSAGE));
    }
}
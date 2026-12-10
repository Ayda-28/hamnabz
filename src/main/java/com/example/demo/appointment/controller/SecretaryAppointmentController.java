package com.example.demo.appointment.controller;

import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.service.AppointmentQueryService;
import com.example.demo.security.CurrentUserProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

/** نوبت‌های پزشکِ منشی، همراه با شماره‌ی تماس بیمار (بدون هیچ اطلاعات پزشکی). */
@RestController
@RequestMapping("/api/secretaries/me/appointments")
public class SecretaryAppointmentController {

    private final AppointmentQueryService service;
    private final CurrentUserProvider currentUser;

    public SecretaryAppointmentController(AppointmentQueryService service, CurrentUserProvider currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @Operation(summary = "فهرست نوبت‌های پزشک (منشی)", description = "نوبت‌های پزشک مرتبط با حساب منشی را برمی‌گرداند. اطلاعات پزشکی بیمار نمایش داده نمی‌شود.")
    @GetMapping
    public List<AppointmentView> list() {
        return service.doctorAppointments(currentUser.currentSecretaryDoctorId());
    }
}

package com.example.demo.appointment.controller;

import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.dto.StaffBookRequest;
import com.example.demo.appointment.service.AppointmentQueryService;
import com.example.demo.appointment.service.AppointmentService;
import com.example.demo.security.CurrentUserProvider;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** نوبت‌های پزشکِ منشی (همراه شماره‌ی تماس بیمار، بدون اطلاعات پزشکی) و ثبت نوبت. */
@RestController
@RequestMapping("/api/secretaries/me/appointments")
public class SecretaryAppointmentController {

    private final AppointmentQueryService service;
    private final AppointmentService appointmentService;
    private final CurrentUserProvider currentUser;

    public SecretaryAppointmentController(AppointmentQueryService service,
                                          AppointmentService appointmentService,
                                          CurrentUserProvider currentUser) {
        this.service = service;
        this.appointmentService = appointmentService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<AppointmentView> list() {
        return service.doctorAppointments(currentUser.currentSecretaryDoctorId());
    }

    /** FR-28: ثبت نوبت برای بیمارِ ثبت‌نام‌شده، روی زمان‌های پزشکِ همین منشی. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView book(@Valid @RequestBody StaffBookRequest request) {
        return appointmentService.bookByStaff(currentUser.currentUserId(),
                currentUser.currentSecretaryDoctorId(), request);
    }
}
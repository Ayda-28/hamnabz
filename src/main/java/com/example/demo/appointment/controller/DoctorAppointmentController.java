package com.example.demo.appointment.controller;

import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.dto.StatusChangeRequest;
import com.example.demo.appointment.service.AppointmentQueryService;
import com.example.demo.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

/** لیست نوبت‌های پزشک و تغییر وضعیت نوبت (انجام‌شده / لغوشده). */
@RestController
@RequestMapping("/api/doctors/me/appointments")
public class DoctorAppointmentController {

    private final AppointmentQueryService service;
    private final CurrentUserProvider currentUser;

    public DoctorAppointmentController(AppointmentQueryService service, CurrentUserProvider currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @Operation(summary = "فهرست نوبت‌های من (پزشک)", description = "نوبت‌های پزشک جاری را برمی‌گرداند.")
    @GetMapping
    public List<AppointmentView> list() {
        return service.doctorAppointments(currentUser.currentDoctorId());
    }

    @Operation(summary = "تغییر وضعیت نوبت", description = "وضعیت یک نوبت را به‌روز می‌کند (مثلاً لغو یا انجام‌شده).")
    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeRequest request) {
        service.changeStatusByDoctor(id, currentUser.currentDoctorId(), currentUser.currentUserId(),
                request.status(), request.reason());
    }
}

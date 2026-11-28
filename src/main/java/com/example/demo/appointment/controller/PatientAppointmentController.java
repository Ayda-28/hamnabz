package com.example.demo.appointment.controller;

import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.dto.CancelRequest;
import com.example.demo.appointment.service.AppointmentQueryService;
import com.example.demo.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** مشاهده و لغو نوبت‌های خود بیمار (رزرو نوبت در AppointmentController است). */
@RestController
@RequestMapping("/api/patients/me/appointments")
public class PatientAppointmentController {

    private final AppointmentQueryService service;
    private final CurrentUserProvider currentUser;

    public PatientAppointmentController(AppointmentQueryService service, CurrentUserProvider currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<AppointmentView> list() {
        return service.myAppointments(currentUser.currentPatientId());
    }

    @PostMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id, @Valid @RequestBody(required = false) CancelRequest request) {
        service.cancelByPatient(id, currentUser.currentPatientId(), currentUser.currentUserId(),
                request == null ? null : request.reason());
    }
}

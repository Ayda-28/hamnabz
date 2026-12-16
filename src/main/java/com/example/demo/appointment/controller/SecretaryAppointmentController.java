package com.example.demo.appointment.controller;

import com.example.demo.shared.web.Paging;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.dto.StaffBookRequest;
import com.example.demo.appointment.dto.StatusChangeRequest;
import com.example.demo.appointment.service.AppointmentQueryService;
import com.example.demo.appointment.service.AppointmentService;
import com.example.demo.shared.security.CurrentUserProvider;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;

/** نوبت‌های پزشکِ منشی (همراه شماره‌ی تماس بیمار، بدون اطلاعات پزشکی)، ثبت و لغو نوبت. */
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

    @Operation(summary = "فهرست نوبت‌های پزشک (منشی)", description = "نوبت‌های پزشک مرتبط با حساب منشی را برمی‌گرداند. اطلاعات پزشکی بیمار نمایش داده نمی‌شود. پارامترهای اختیاری page (از ۰) و size (پیش‌فرض ۲۰، حداکثر ۱۰۰)؛ تعداد کل در هدر X-Total-Count.")
    @GetMapping
    public ResponseEntity<List<AppointmentView>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AppointmentView> result = service.doctorAppointments(currentUser.currentSecretaryDoctorId(),
                Paging.of(page, size, Sort.by(Sort.Direction.DESC, "slot.startAt")));
        return ResponseEntity.ok()
                .header(Paging.TOTAL_COUNT_HEADER, String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }

    /** FR-28: ثبت نوبت برای بیمارِ ثبت‌نام‌شده، روی زمان‌های پزشکِ همین منشی. */
    @Operation(summary = "ثبت نوبت برای بیمار توسط منشی", description = "نوبت را با کد ملی و تلفن بیمار ثبت‌شده برای یکی از زمان‌های آزاد پزشک مرتبط رزرو می‌کند. بیمار مهمان ساخته نمی‌شود.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView book(@Valid @RequestBody StaffBookRequest request) {
        return appointmentService.bookByStaff(currentUser.currentUserId(),
                currentUser.currentSecretaryDoctorId(), request);
    }

    /** FR-29: منشی فقط می‌تواند نوبت را لغو کند؛ «انجام‌شده» فقط کارِ پزشک است. */
    @Operation(summary = "تغییر وضعیت نوبت توسط منشی", description = "منشی فقط می‌تواند نوبت پزشک مرتبط خود را لغو کند؛ سایر تغییرات وضعیت برای منشی مجاز نیست.")
    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeRequest request) {
        if (!"CANCELLED".equals(request.status())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "منشی فقط می‌تواند نوبت را لغو کند");
        }
        service.cancelBySecretary(id, currentUser.currentSecretaryDoctorId(),
                currentUser.currentUserId(), request.reason());
    }
}
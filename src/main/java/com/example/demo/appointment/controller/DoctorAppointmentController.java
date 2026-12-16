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
import io.swagger.v3.oas.annotations.Operation;

/**
 * لیست نوبت‌های پزشک، ثبت نوبت برای بیمار، و تغییر وضعیت (انجام‌شده / لغوشده).
 */
@RestController
@RequestMapping("/api/doctors/me/appointments")
public class DoctorAppointmentController {

    private final AppointmentQueryService service;
    private final AppointmentService appointmentService;
    private final CurrentUserProvider currentUser;

    public DoctorAppointmentController(AppointmentQueryService service,
                                       AppointmentService appointmentService,
                                       CurrentUserProvider currentUser) {
        this.service = service;
        this.appointmentService = appointmentService;
        this.currentUser = currentUser;
    }

    @Operation(summary = "فهرست نوبت‌های من (پزشک)", description = "نوبت‌های پزشک جاری را برمی‌گرداند. پارامترهای اختیاری page (از ۰) و size (پیش‌فرض ۲۰، حداکثر ۱۰۰)؛ تعداد کل در هدر X-Total-Count.")
    @GetMapping
    public ResponseEntity<List<AppointmentView>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AppointmentView> result = service.doctorAppointments(currentUser.currentDoctorId(),
                Paging.of(page, size, Sort.by(Sort.Direction.DESC, "slot.startAt")));
        return ResponseEntity.ok()
                .header(Paging.TOTAL_COUNT_HEADER, String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }

    /**
     * FR-28: ثبت نوبت برای بیمارِ ثبت‌نام‌شده.
     */
    @Operation(summary = "ثبت نوبت برای بیمار توسط پزشک", description = "نوبت را با کد ملی و تلفن بیمار ثبت‌شده برای یکی از زمان‌های آزاد خود رزرو می‌کند.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView book(@Valid @RequestBody StaffBookRequest request) {
        return appointmentService.bookByStaff(currentUser.currentUserId(),
                currentUser.currentDoctorId(), request);
    }

    @Operation(summary = "تغییر وضعیت نوبت", description = "وضعیت یک نوبت را به‌روز می‌کند (مثلاً لغو یا انجام‌شده).")
    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeRequest request) {
        service.changeStatusByDoctor(id, currentUser.currentDoctorId(), currentUser.currentUserId(),
                request.status(), request.reason());
    }
}

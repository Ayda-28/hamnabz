package com.example.demo.appointment.controller;

import com.example.demo.shared.web.Paging;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.dto.CancelRequest;
import com.example.demo.appointment.service.AppointmentQueryService;
import com.example.demo.shared.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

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

    @Operation(summary = "فهرست نوبت‌های من", description = "نوبت‌های بیمار جاری را همراه با وضعیت هر نوبت برمی‌گرداند. پارامترهای اختیاری page (از ۰) و size (پیش‌فرض ۲۰، حداکثر ۱۰۰)؛ تعداد کل در هدر X-Total-Count.")
    @GetMapping
    public ResponseEntity<List<AppointmentView>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AppointmentView> result = service.myAppointments(currentUser.currentPatientId(),
                Paging.of(page, size, Sort.by(Sort.Direction.DESC, "slot.startAt")));
        return ResponseEntity.ok()
                .header(Paging.TOTAL_COUNT_HEADER, String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }

    @Operation(summary = "لغو نوبت توسط بیمار", description = "نوبت مشخص‌شده را لغو می‌کند. لغو تا ۲۴ ساعت قبل از زمان نوبت مجاز است.")
    @PostMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id, @Valid @RequestBody(required = false) CancelRequest request) {
        service.cancelByPatient(id, currentUser.currentPatientId(), currentUser.currentUserId(),
                request == null ? null : request.reason());
    }
}

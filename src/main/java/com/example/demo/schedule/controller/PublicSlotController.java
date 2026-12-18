package com.example.demo.schedule.controller;

import com.example.demo.schedule.dto.SlotResponse;
import com.example.demo.schedule.service.TimeSlotService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/public/doctors")
// PublicSlotController: درخواست‌های ورودی این قابلیت را دریافت و به لایهٔ سرویس هدایت می‌کند.
public class PublicSlotController {

    // احراز هویت و اعتبارسنجی ورودی پیش از اجرای عملیات اصلی انجام می‌شود.
    private final TimeSlotService timeSlotService;

    // پاسخ این مسیر باید با قرارداد API هماهنگ بماند تا مصرف‌کنندگان دچار ناسازگاری نشوند.
    public PublicSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @Operation(summary = "زمان‌های آزاد پزشک", description = "زمان‌های آزاد آینده‌ی پزشک مشخص‌شده را برمی‌گرداند. نیازی به ورود ندارد.")
    @GetMapping("/{doctorId}/slots")
    public ResponseEntity<List<SlotResponse>> slots(@PathVariable Long doctorId) {
        return ResponseEntity.ok(
                timeSlotService.getPublicSlots(doctorId).stream()
                        .map(SlotResponse::from)
                        .toList());
    }
}

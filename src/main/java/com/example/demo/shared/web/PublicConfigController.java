package com.example.demo.shared.web;

import com.example.demo.appointment.config.AppointmentRules;
import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** NFR-24: تنظیمات عمومی که فرانت‌اند به‌جای عدد ثابت از سرور می‌گیرد. نیازی به ورود ندارد. */
@RestController
@RequestMapping("/api/public/config")
public class PublicConfigController {

    private final AppointmentRules rules;

    public PublicConfigController(AppointmentRules rules) {
        this.rules = rules;
    }

    @Operation(summary = "تنظیمات عمومی نوبت‌دهی",
            description = "حداقل ساعت مانده تا نوبت برای لغو توسط بیمار (cancelMinHours) را برمی‌گرداند. نیازی به ورود ندارد.")
    @GetMapping
    public Map<String, Long> config() {
        return Map.of("cancelMinHours", rules.getPatientCancelMinHours());
    }
}

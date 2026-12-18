package com.example.demo.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DeactivateDoctorRequest {

    @NotBlank(message = "دلیل غیرفعال‌سازی الزامی است")
    @Size(max = 250, message = "دلیل غیرفعال‌سازی حداکثر ۲۵۰ کاراکتر است")
    public String reason;
}
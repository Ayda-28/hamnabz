package com.example.demo.appointment.dto;

import jakarta.validation.constraints.Size;

public record CancelRequest(
        @Size(max = 200, message = "دلیل لغو نباید بیشتر از ۲۰۰ کاراکتر باشد")
        String reason
) {}

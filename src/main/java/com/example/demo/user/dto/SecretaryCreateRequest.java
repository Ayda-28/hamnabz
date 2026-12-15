package com.example.demo.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SecretaryCreateRequest {
    @NotBlank(message = "نام نمی‌تواند خالی باشد")
    @Size(max = 60, message = "نام حداکثر ۶۰ کاراکتر است")
    public String firstName;

    @NotBlank(message = "نام خانوادگی نمی‌تواند خالی باشد")
    @Size(max = 60, message = "نام خانوادگی حداکثر ۶۰ کاراکتر است")
    public String lastName;

    @NotBlank(message = "نام کاربری نمی‌تواند خالی باشد")
    @Size(max = 50, message = "نام کاربری حداکثر ۵۰ کاراکتر است")
    public String username;

    @NotBlank(message = "رمز عبور نمی‌تواند خالی باشد")
    @Size(min = 8, message = "رمز عبور باید حداقل ۸ کاراکتر باشد")
    public String password;
}
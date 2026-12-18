package com.example.demo.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.example.demo.shared.validation.NationalCode;

public class PatientProfileRequest {

    @NotBlank(message = "نام نمی‌تواند خالی باشد")
    @Pattern(regexp = "^[\\p{L} ]+$", message = "نام فقط باید شامل حروف باشد")
    private String firstName;

    @NotBlank(message = "نام خانوادگی نمی‌تواند خالی باشد")
    @Pattern(regexp = "^[\\p{L} ]+$", message = "نام خانوادگی فقط باید شامل حروف باشد")
    private String lastName;

    @NotBlank(message = "کد ملی نمی‌تواند خالی باشد")
    @Size(min = 10, max = 10, message = "کد ملی باید دقیقاً ۱۰ رقم باشد")
    @NationalCode
    private String nationalCode;

    @NotBlank(message = "شماره موبایل نمی‌تواند خالی باشد")
    @Pattern(regexp = "^09\\d{9}$", message = "شماره موبایل باید با ۰۹ شروع شود و ۱۱ رقم باشد")
    private String phone;

    // Getters and Setters
    // متدهای دریافت و به‌روزرسانی مقادیر فیلدها.
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getNationalCode() { return nationalCode; }
    public void setNationalCode(String nationalCode) { this.nationalCode = nationalCode; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
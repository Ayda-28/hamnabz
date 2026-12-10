/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.appointment.dto;

/**
 *
 * @author Parand
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** درخواست ثبت نوبت توسط پزشک یا منشی برای بیمارِ ثبت‌نام‌شده. */
public record StaffBookRequest(
        @NotNull(message = "شناسه‌ی زمان الزامی است")
        Long slotId,

        @NotBlank(message = "کد ملی الزامی است")
        @Pattern(regexp = "^\\d{10}$", message = "کد ملی باید ۱۰ رقم باشد")
        String nationalCode,

        @NotBlank(message = "شماره موبایل الزامی است")
        @Pattern(regexp = "^09\\d{9}$", message = "شماره موبایل باید با ۰۹ شروع شود و ۱۱ رقم باشد")
        String phone
) {}
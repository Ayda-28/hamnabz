/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.admin.dto;

/**
 *
 * @author Parand
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DeactivateDoctorRequest {

    @NotBlank(message = "دلیل غیرفعال‌سازی الزامی است")
    @Size(max = 250, message = "دلیل غیرفعال‌سازی حداکثر ۲۵۰ کاراکتر است")
    public String reason;
}
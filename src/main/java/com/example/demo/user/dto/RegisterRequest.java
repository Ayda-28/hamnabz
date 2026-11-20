/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.dto;

/**
 *
 * @author Parand
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "نام کاربری الزامی است")
    @Size(min = 4, max = 50, message = "نام کاربری باید بین ۴ تا ۵۰ کاراکتر باشد")
    private String username;

    @NotBlank(message = "رمز عبور الزامی است")
    @Size(min = 8, message = "رمز عبور باید حداقل ۸ کاراکتر باشد")
    private String password;

    @NotBlank(message = "شماره موبایل الزامی است")
    @Pattern(regexp = "^09\\d{9}$", message = "فرمت شماره موبایل صحیح نیست")
    private String phone;

    // فیلدهای مربوط به بیمار
    private String nationalCode;
    private String firstName;
    private String lastName;

    // فیلدهای مربوط به پزشک
    private String medicalCode;
    private String specialty;

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNationalCode() { return nationalCode; }
    public void setNationalCode(String nationalCode) { this.nationalCode = nationalCode; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getMedicalCode() { return medicalCode; }
    public void setMedicalCode(String medicalCode) { this.medicalCode = medicalCode; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
}
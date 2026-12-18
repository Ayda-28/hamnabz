package com.example.demo.user.dto;

import jakarta.validation.constraints.AssertTrue;
import com.example.demo.shared.validation.NationalCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "رمز عبور الزامی است")
    @Size(min = 8, message = "رمز عبور باید حداقل ۸ کاراکتر باشد")
    private String password;

    @NotBlank(message = "شماره موبایل الزامی است")
    @Pattern(regexp = "^09\\d{9}$", message = "فرمت شماره موبایل صحیح نیست")
    private String phone;

    @NotBlank(message = "کد ملی الزامی است")
    @Pattern(regexp = "^\\d{10}$", message = "کد ملی باید ۱۰ رقم باشد")
    @NationalCode
    private String nationalCode;

    @NotBlank(message = "نام الزامی است")
    @Size(max = 60, message = "نام حداکثر ۶۰ کاراکتر است")
    private String firstName;

    @NotBlank(message = "نام خانوادگی الزامی است")
    @Size(max = 60, message = "نام خانوادگی حداکثر ۶۰ کاراکتر است")
    private String lastName;

    @AssertTrue(message = "پذیرش رضایت‌نامه الزامی است")
    private boolean consentAccepted;

    // Getters and Setters
    // متدهای دریافت و به‌روزرسانی مقادیر فیلدها.
    public boolean isConsentAccepted() { return consentAccepted; }
    public void setConsentAccepted(boolean consentAccepted) { this.consentAccepted = consentAccepted; }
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
}
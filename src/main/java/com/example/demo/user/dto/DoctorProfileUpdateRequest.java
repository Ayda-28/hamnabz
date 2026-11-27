package com.example.demo.user.dto;

import jakarta.validation.constraints.*;

public class DoctorProfileUpdateRequest {

    @NotBlank(message = "نام نمی‌تواند خالی باشد")
    private String firstName;

    @NotBlank(message = "نام خانوادگی نمی‌تواند خالی باشد")
    private String lastName;

    @NotBlank(message = "تخصص نمی‌تواند خالی باشد")
    private String specialty;

    @NotBlank(message = "نام مطب نمی‌تواند خالی باشد")
    private String clinicName;

    @NotBlank(message = "آدرس مطب نمی‌تواند خالی باشد")
    private String clinicAddress;

    @NotNull(message = "سابقه کار نمی‌تواند خالی باشد")
    @Min(value = 0, message = "سابقه کار نمی‌تواند منفی باشد")
    @Max(value = 80, message = "سابقه کار معتبر نیست")
    private Short experienceYears;

    @NotBlank(message = "مدرک تحصیلی نمی‌تواند خالی باشد")
    private String education;

    // Getters and Setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getClinicName() { return clinicName; }
    public void setClinicName(String clinicName) { this.clinicName = clinicName; }
    public String getClinicAddress() { return clinicAddress; }
    public void setClinicAddress(String clinicAddress) { this.clinicAddress = clinicAddress; }
    public Short getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Short experienceYears) { this.experienceYears = experienceYears; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
}
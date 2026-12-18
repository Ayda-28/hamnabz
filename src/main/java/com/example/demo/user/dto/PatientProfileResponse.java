package com.example.demo.user.dto;

public class PatientProfileResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String nationalCode;
    private String phone;

    public PatientProfileResponse(Long id, String firstName, String lastName, String nationalCode, String phone) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalCode = nationalCode;
        this.phone = phone;
    }

    // Getters
    // متدهای دریافت مقادیر فیلدها.
    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getNationalCode() { return nationalCode; }
    public String getPhone() { return phone; }
}
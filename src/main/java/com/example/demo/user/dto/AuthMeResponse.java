/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.dto;

/**
 *
 * @author Parand
 */
public class AuthMeResponse {
    private Long id;
    private String role;
    private String fullName;
    private Long doctorId;

    public AuthMeResponse(Long id, String role, String fullName, Long doctorId) {
        this.id = id;
        this.role = role;
        this.fullName = fullName;
        this.doctorId = doctorId;
    }

    public Long getId() { return id; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
    public Long getDoctorId() { return doctorId; }
}
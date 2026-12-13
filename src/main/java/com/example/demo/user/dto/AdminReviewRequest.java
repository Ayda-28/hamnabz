/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.dto;

/**
 *
 * @author Parand
 */
public class AdminReviewRequest {
    @NotNull(message = "وضعیت تأیید الزامی است")
    public Boolean approve;

    public String rejectionReason;
}
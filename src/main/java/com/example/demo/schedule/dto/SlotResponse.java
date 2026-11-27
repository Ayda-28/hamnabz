/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.dto;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.entity.TimeSlot;
import java.time.LocalDateTime;

public record SlotResponse(Long id, LocalDateTime startAt, LocalDateTime endAt) {
    public static SlotResponse from(TimeSlot s) {
        return new SlotResponse(s.getId(), s.getStartAt(), s.getEndAt());
    }
}
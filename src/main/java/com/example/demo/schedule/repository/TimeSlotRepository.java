/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.schedule.repository;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    // پیدا کردن زمان‌های آزاد یک پزشک (برای نمایش به بیمار)
    List<TimeSlot> findByDoctorIdAndStatus(Long doctorId, com.example.demo.schedule.enums.SlotStatus status);
}
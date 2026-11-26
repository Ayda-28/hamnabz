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
import com.example.demo.schedule.enums.SlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findByDoctorIdAndStatus(Long doctorId, SlotStatus status);
    List<TimeSlot> findByDoctorIdAndStartAtBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
    
    // برای بررسی تکراری نبودن زمان قبل از ذخیره
    boolean existsByDoctorIdAndStartAt(Long doctorId, LocalDateTime startAt);
}
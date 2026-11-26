/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.example.demo.schedule.repository;

/**
 *
 * @author Parand
 */
import com.example.demo.schedule.entity.DoctorLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DoctorLeaveRepository extends JpaRepository<DoctorLeave, Long> {
    // پیدا کردن مرخصی‌های یک پزشک در یک بازه
    List<DoctorLeave> findByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long doctorId, LocalDate endDate, LocalDate startDate);
}
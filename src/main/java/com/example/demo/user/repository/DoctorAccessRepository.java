/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.repository;

/**
 *
 * @author Parand
 */
import com.example.demo.user.entity.DoctorAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DoctorAccessRepository extends JpaRepository<DoctorAccess, Long> {
    // پیدا کردن دسترسی بین یک بیمار و پزشک خاص
    Optional<DoctorAccess> findByPatientIdAndDoctorId(Long patientId, Long doctorId);
}
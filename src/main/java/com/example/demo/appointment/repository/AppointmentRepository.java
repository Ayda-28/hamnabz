/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.appointment.repository;

/**
 *
 * @author Parand
 */
import com.example.demo.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    // لیست نوبت‌های یک بیمار
    List<Appointment> findByPatientId(Long patientId);
    
    // لیست نوبت‌های یک پزشک (از طریق TimeSlot)
    List<Appointment> findBySlotDoctorId(Long doctorId); 
}
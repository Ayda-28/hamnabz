package com.example.demo.repository;

import com.example.demo.entity.Visit;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    Optional<Visit> findByAppointmentId(Long appointmentId);

    List<Visit> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    List<Visit> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
}
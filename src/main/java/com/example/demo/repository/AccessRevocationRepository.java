package com.example.demo.repository;

import com.example.demo.user.domain.AccessRevocation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessRevocationRepository extends JpaRepository<AccessRevocation, Long> {

    Optional<AccessRevocation> findByPatientIdAndDoctorId(Long patientId, Long doctorId);

    boolean existsByPatientIdAndDoctorIdAndRestoredAtIsNull(Long patientId, Long doctorId);

    List<AccessRevocation> findByPatientId(Long patientId);
}
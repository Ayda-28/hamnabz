package com.example.demo.repository;

import com.example.demo.user.domain.Patient;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUserId(Long userId);
    Optional<Patient> findByNationalCode(String nationalCode);

    boolean existsByNationalCode(String nationalCode);
}


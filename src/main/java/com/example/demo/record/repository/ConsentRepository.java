package com.example.demo.record.repository;

import com.example.demo.record.domain.Consent;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsentRepository extends JpaRepository<Consent, Long> {

    boolean existsByPatientId(Long patientId);

    Optional<Consent> findFirstByPatientIdOrderByAcceptedAtDesc(Long patientId);
}
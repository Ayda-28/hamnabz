package com.example.demo.repository;

import com.example.demo.user.domain.Consent;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsentRepository extends JpaRepository<Consent, Long> {

    boolean existsByPatientId(Long patientId);

    Optional<Consent> findFirstByPatientIdOrderByAcceptedAtDesc(Long patientId);
}
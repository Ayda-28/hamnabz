package com.example.demo.repository;

import com.example.demo.user.domain.Prescription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByVisitId(Long visitId);
}
package com.example.demo.record.repository;

import com.example.demo.record.domain.Prescription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByVisitId(Long visitId);
}
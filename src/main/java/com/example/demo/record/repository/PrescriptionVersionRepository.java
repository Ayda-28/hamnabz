package com.example.demo.record.repository;

import com.example.demo.record.domain.PrescriptionVersion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionVersionRepository extends JpaRepository<PrescriptionVersion, Long> {

    List<PrescriptionVersion> findByPrescriptionIdOrderByVersionNoDesc(Long prescriptionId);

    Optional<PrescriptionVersion> findFirstByPrescriptionIdOrderByVersionNoDesc(Long prescriptionId);
}
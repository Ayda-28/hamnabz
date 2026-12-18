package com.example.demo.record.repository;

import com.example.demo.record.domain.MedicalInfo;
import com.example.demo.record.domain.MedicalInfoType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalInfoRepository extends JpaRepository<MedicalInfo, Long> {

    List<MedicalInfo> findByPatientId(Long patientId);

    List<MedicalInfo> findByPatientIdAndType(Long patientId, MedicalInfoType type);

    Optional<MedicalInfo> findByIdAndPatientId(Long id, Long patientId);
}
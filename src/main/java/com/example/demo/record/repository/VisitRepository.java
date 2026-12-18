package com.example.demo.record.repository;

import com.example.demo.record.domain.Visit;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    Optional<Visit> findByAppointmentId(Long appointmentId);

    List<Visit> findByPatientIdOrderByCreatedAtDesc(Long patientId);

//    List<Visit> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);

    // ویزیت‌هایی که همین پزشک برای همین بیمار ثبت کرده (صفحه‌ی پرونده‌ی پزشک)
    List<Visit> findByDoctorIdAndPatientIdOrderByCreatedAtDesc(Long doctorId, Long patientId);
}

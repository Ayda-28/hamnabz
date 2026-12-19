package com.example.demo.user.repository;

import com.example.demo.user.domain.Patient;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUserId(Long userId);
    Optional<Patient> findByNationalCode(String nationalCode);

    boolean existsByNationalCode(String nationalCode);

    /** قفل ردیف بیمار تا دو رزرو هم‌زمان او قاعدهٔ فاصلهٔ نوبت‌ها را دور نزنند. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Patient p where p.id = :id")
    Optional<Patient> findByIdForUpdate(@Param("id") Long id);
}


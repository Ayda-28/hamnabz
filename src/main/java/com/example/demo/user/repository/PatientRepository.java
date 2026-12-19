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

    /**
     * بیمار را با قفل ردیف می‌خواند تا چند درخواست هم‌زمانِ یک بیمار پشت‌سرهم
     * اجرا شوند و بررسی تداخل نوبت‌های او (مثلاً دو نوبت هم‌زمان) دور زده نشود.
     * ترتیب قفل‌ها همیشه «اول زمان، بعد بیمار» است تا بن‌بست (deadlock) پیش نیاید.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Patient p where p.id = :id")
    Optional<Patient> findByIdForUpdate(@Param("id") Long id);
}


package com.example.demo.repository;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.enums.ApprovalStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserId(Long userId);

    boolean existsByMedicalLicenseNo(String medicalLicenseNo);

    List<Doctor> findByApprovalStatus(ApprovalStatus status);

    long countByApprovalStatus(ApprovalStatus status);

    @Query("""
            select d from Doctor d join d.user u
            where d.approvalStatus = com.example.demo.entity.enums.ApprovalStatus.APPROVED
              and (lower(concat(u.firstName, ' ', u.lastName)) like lower(concat('%', :query, '%'))
                   or lower(d.specialty) like lower(concat('%', :query, '%')))
            """)
    Page<Doctor> searchApproved(@Param("query") String query, Pageable pageable);

    // متد جدید: قفل کردن ردیف پزشک برای جلوگیری از تداخل هم‌زمانی
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Doctor d where d.id = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") Long id);
}
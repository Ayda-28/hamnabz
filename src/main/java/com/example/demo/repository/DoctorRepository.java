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
            select d from Doctor d
            where d.approvalStatus = com.example.demo.entity.enums.ApprovalStatus.APPROVED
              and (:query = '' or lower(d.user.firstName) like lower(concat('%', :query, '%'))
                   or lower(d.user.lastName) like lower(concat('%', :query, '%'))
                   or lower(d.specialty) like lower(concat('%', :query, '%')))
              and (:city = '' or d.city = :city)
            """)
    Page<Doctor> searchApproved(@Param("query") String query,
                                @Param("city") String city,
                                Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Doctor d where d.id = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") Long id);
}
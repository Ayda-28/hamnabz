package com.example.demo.user.repository;

import com.example.demo.user.domain.Doctor;
import com.example.demo.user.ApprovalStatus;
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

//    long countByApprovalStatus(ApprovalStatus status);

    default Page<Doctor> searchApproved(String query, String city, Pageable pageable) {
        return searchApprovedQuery(query, city, ApprovalStatus.APPROVED, pageable);
    }

    @Query("""
            select d from Doctor d
            where d.approvalStatus = :approved
              and (:query = ''
                   or lower(concat(d.user.firstName, ' ', d.user.lastName)) like lower(concat('%', :query, '%'))
                   or lower(concat(d.user.lastName, ' ', d.user.firstName)) like lower(concat('%', :query, '%'))
                   or lower(d.specialty) like lower(concat('%', :query, '%')))
              and (:city = '' or d.city = :city)
            """)
    Page<Doctor> searchApprovedQuery(@Param("query") String query,
                                     @Param("city") String city,
                                     @Param("approved") ApprovalStatus approved,
                                     Pageable pageable);

    /**
     * پزشک را با قفل ردیف می‌خواند تا تغییرات هم‌زمان روی همان پزشک
     * (مثلاً تأیید یا غیرفعال‌سازی) پشت‌سرهم اجرا شوند.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Doctor d where d.id = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") Long id);
}
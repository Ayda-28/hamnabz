package com.example.demo.schedule.repository;

import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.schedule.domain.SlotStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByDoctorIdAndStatus(Long doctorId, SlotStatus status);

    List<TimeSlot> findByDoctorIdAndStatusAndStartAtBetweenOrderByStartAt(
            Long doctorId, SlotStatus status, LocalDateTime from, LocalDateTime to);

    List<TimeSlot> findByDoctorIdAndStartAtBetweenOrderByStartAt(
            Long doctorId, LocalDateTime from, LocalDateTime to);

    boolean existsByDoctorIdAndStartAt(Long doctorId, LocalDateTime startAt);

    /**
     * زمان را با قفل ردیف (PESSIMISTIC_WRITE) می‌خواند تا دو رزرو هم‌زمان
     * یک زمان را نگیرند: درخواست دوم تا پایان تراکنش اول منتظر می‌ماند و
     * بعد وضعیت به‌روز زمان را می‌بیند. قید یکتایی دیتابیس آخرین خط دفاع است.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from TimeSlot s where s.id = :id")
    Optional<TimeSlot> findByIdForUpdate(@Param("id") Long id);

    // متدهای جدید برای شمارش و ظرفیت
    long countByDoctorIdAndStartAtBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
}
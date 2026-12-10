package com.example.demo.repository;

import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.enums.SlotStatus;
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from TimeSlot s where s.id = :id")
    Optional<TimeSlot> findByIdForUpdate(@Param("id") Long id);

    // متدهای جدید برای شمارش و ظرفیت
    long countByDoctorIdAndStartAtBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
}
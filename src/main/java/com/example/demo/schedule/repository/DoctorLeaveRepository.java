package com.example.demo.schedule.repository;

import com.example.demo.schedule.domain.DoctorLeave;
import com.example.demo.schedule.domain.TimeSlot;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// DoctorLeaveRepository: دسترسی داده‌ای موردنیاز این بخش را فراهم می‌کند.
public interface DoctorLeaveRepository extends JpaRepository<DoctorLeave, Long> {
    // امضای متدهای مخزن با نام‌گذاری و قراردادهای پرس‌وجوی Spring Data هماهنگ است.
    // تغییر این پرس‌وجوها باید با نیازهای صفحه‌بندی و ترتیب نتایج سنجیده شود.


    List<DoctorLeave> findByDoctorIdOrderByStartAtDesc(Long doctorId);

    @Query("""
            select count(l) from DoctorLeave l
            where l.doctor.id = :doctorId
              and l.startAt < :end
              and l.endAt > :start
            """)
    long countOverlapping(@Param("doctorId") Long doctorId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);

    /** آیا بازه‌ی این زمان با یکی از مرخصی‌های پزشک تداخل دارد؟ */
    default boolean isOnLeave(TimeSlot slot) {
        return countOverlapping(slot.getDoctor().getId(), slot.getStartAt(), slot.getEndAt()) > 0;
    }
}
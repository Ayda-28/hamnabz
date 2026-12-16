package com.example.demo.appointment.repository;

import com.example.demo.appointment.domain.Appointment;
import com.example.demo.appointment.domain.AppointmentStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdOrderBySlotStartAtDesc(Long patientId);

    List<Appointment> findBySlotDoctorIdOrderBySlotStartAtDesc(Long doctorId);

    /** NFR-14: نسخهٔ صفحه‌بندی‌شده؛ ترتیب از Pageable (معمولاً slot.startAt نزولی) می‌آید. */
    Page<Appointment> findByPatientId(Long patientId, Pageable pageable);

    Page<Appointment> findBySlotDoctorId(Long doctorId, Pageable pageable);

    List<Appointment> findBySlotDoctorIdAndStatusAndSlotStartAtAfter(
            Long doctorId, AppointmentStatus status, LocalDateTime after);

    /**
     * B1-11: یافتن نوبت‌های آینده‌ی یک بیمار با وضعیت مشخص.
     * در حذف نرم حساب بیمار برای لغو نوبت‌های RESERVED آینده استفاده می‌شود.
     */
    List<Appointment> findByPatientIdAndStatusAndSlotStartAtAfter(
            Long patientId, AppointmentStatus status, LocalDateTime after);

    long countByStatus(AppointmentStatus status);

    Page<Appointment> findAllByOrderBySlotStartAtDesc(Pageable pageable);

    default long countRelatedAppointments(Long doctorId, Long patientId, LocalDateTime now) {
        return countRelatedAppointmentsQuery(doctorId, patientId, now,
                AppointmentStatus.RESERVED, AppointmentStatus.COMPLETED);
    }

    // وضعیت‌ها پارامتری هستند: Hibernate مسیر کامل enum را داخل JPQL نمی‌فهمد
    @Query("""
            select count(a) from Appointment a
            where a.slot.doctor.id = :doctorId
              and a.patient.id = :patientId
              and ((a.status = :reserved and a.slot.startAt > :now)
                   or a.status = :completed)
            """)
    long countRelatedAppointmentsQuery(@Param("doctorId") Long doctorId,
                                       @Param("patientId") Long patientId,
                                       @Param("now") LocalDateTime now,
                                       @Param("reserved") AppointmentStatus reserved,
                                       @Param("completed") AppointmentStatus completed);

    default long countBookedAppointmentsInRange(Long doctorId, LocalDateTime from, LocalDateTime to) {
        return countBookedAppointmentsInRangeQuery(doctorId, from, to, AppointmentStatus.RESERVED);
    }

    @Query("""
            select count(a) from Appointment a
            where a.slot.doctor.id = :doctorId
              and a.status = :reserved
              and a.slot.startAt >= :from
              and a.slot.startAt < :to
            """)
    long countBookedAppointmentsInRangeQuery(@Param("doctorId") Long doctorId,
                                             @Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             @Param("reserved") AppointmentStatus reserved);
}
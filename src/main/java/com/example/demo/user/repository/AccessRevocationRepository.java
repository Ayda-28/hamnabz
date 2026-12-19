package com.example.demo.user.repository;

import com.example.demo.user.domain.AccessRevocation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// AccessRevocationRepository: دسترسی داده‌ای موردنیاز این بخش را فراهم می‌کند.
public interface AccessRevocationRepository extends JpaRepository<AccessRevocation, Long> {
    // امضای متدهای مخزن با نام‌گذاری و قراردادهای پرس‌وجوی Spring Data هماهنگ است.
    // تغییر این پرس‌وجوها باید با نیازهای صفحه‌بندی و ترتیب نتایج سنجیده شود.


    Optional<AccessRevocation> findByPatientIdAndDoctorId(Long patientId, Long doctorId);

    boolean existsByPatientIdAndDoctorIdAndRestoredAtIsNull(Long patientId, Long doctorId);

    List<AccessRevocation> findByPatientId(Long patientId);
}
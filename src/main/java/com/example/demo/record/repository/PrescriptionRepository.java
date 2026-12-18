package com.example.demo.record.repository;

import com.example.demo.record.domain.Prescription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// PrescriptionRepository: دسترسی داده‌ای موردنیاز این بخش را فراهم می‌کند.
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    // امضای متدهای مخزن با نام‌گذاری و قراردادهای پرس‌وجوی Spring Data هماهنگ است.
    // تغییر این پرس‌وجوها باید با نیازهای صفحه‌بندی و ترتیب نتایج سنجیده شود.


    List<Prescription> findByVisitId(Long visitId);
}
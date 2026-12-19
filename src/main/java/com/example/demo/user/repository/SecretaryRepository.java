package com.example.demo.user.repository;

import com.example.demo.user.domain.Secretary;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// SecretaryRepository: دسترسی داده‌ای موردنیاز این بخش را فراهم می‌کند.
public interface SecretaryRepository extends JpaRepository<Secretary, Long> {
    // امضای متدهای مخزن با نام‌گذاری و قراردادهای پرس‌وجوی Spring Data هماهنگ است.
    // تغییر این پرس‌وجوها باید با نیازهای صفحه‌بندی و ترتیب نتایج سنجیده شود.


    Optional<Secretary> findByUserId(Long userId);

    List<Secretary> findByDoctorId(Long doctorId);
}
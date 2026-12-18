package com.example.demo.notification.repository;

import com.example.demo.notification.domain.Notification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndReadFalse(Long userId);

    // ۵۰ اعلان آخر کاربر، جدیدترین اول
    List<Notification> findTop50ByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    // فقط اعلان‌های خود کاربر (اعلان دیگران «یافت نشد» می‌دهد)
    Optional<Notification> findByIdAndUserId(Long id, Long userId);

    List<Notification> findByUserIdAndReadFalse(Long userId);
}

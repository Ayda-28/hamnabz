package com.example.demo.notification.service;

import com.example.demo.appointment.domain.Appointment;
import com.example.demo.notification.domain.Notification;
import com.example.demo.user.User;
import com.example.demo.notification.repository.NotificationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.notification.dto.NotificationView;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public void createNotification(Long userId, String message) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setType("INFO");
            notification.setMessage(message);
            notificationRepository.save(notification);
        }
    }

    /** اعلان مرتبط با یک نوبت (مثلاً لغو نوبت)؛ با نوع مشخص تا فرانت بتواند تفکیک کند. */
    public void createNotification(User user, Appointment appointment, String type, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setAppointment(appointment);
        notification.setType(type);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // ---------------- اعلان‌های درون‌سیستمی همه‌ی نقش‌ها (/api/notifications)

    /** ۵۰ اعلان آخر کاربر، جدیدترین اول. */
    @Transactional(readOnly = true)
    public List<NotificationView> listLatest(Long userId) {
        return notificationRepository.findTop50ByUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(n -> new NotificationView(
                        n.getId(),
                        n.getType(),
                        n.getMessage(),
                        n.getAppointment() == null ? null : n.getAppointment().getId(),
                        n.isRead(),
                        n.getCreatedAt()))
                .toList();
    }

    public long unreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markRead(Long userId, Long notificationId) {
        // اعلان دیگران «یافت نشد» می‌دهد
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "اعلان یافت نشد"));
        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public void markAllRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}

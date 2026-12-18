package com.example.demo.notification.controller;

import com.example.demo.shared.security.CurrentUserProvider;
import com.example.demo.notification.dto.NotificationView;
import com.example.demo.notification.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;

/** اعلان‌های درون‌سیستمی کاربر واردشده (همه‌ی نقش‌ها). */
@RestController
@RequestMapping("/api/notifications")
public class UserNotificationController {

    private final NotificationService service;
    private final CurrentUserProvider currentUser;

    public UserNotificationController(NotificationService service, CurrentUserProvider currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @Operation(summary = "فهرست اعلان‌ها", description = "اعلان‌های درون‌سیستمی کاربر جاری را برمی‌گرداند.")
    @GetMapping
    public List<NotificationView> list() {
        return service.listLatest(currentUser.currentUserId());
    }

    @Operation(summary = "تعداد اعلان‌های خوانده‌نشده", description = "تعداد اعلان‌های خوانده‌نشده‌ی کاربر جاری را برمی‌گرداند.")
    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        return Map.of("count", service.unreadCount(currentUser.currentUserId()));
    }

    @Operation(summary = "علامت‌گذاری یک اعلان", description = "یک اعلان مشخص را خوانده‌شده علامت می‌زند.")
    @PatchMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable Long id) {
        service.markRead(currentUser.currentUserId(), id);
    }

    @Operation(summary = "علامت‌گذاری همه‌ی اعلان‌ها", description = "همه‌ی اعلان‌های خوانده‌نشده‌ی کاربر جاری را خوانده‌شده علامت می‌زند.")
    @PostMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead() {
        service.markAllRead(currentUser.currentUserId());
    }
}

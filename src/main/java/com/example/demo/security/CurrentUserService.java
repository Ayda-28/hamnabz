package com.example.demo.security;

import com.example.demo.user.entity.User;
import com.example.demo.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * سرویس کمکی برای گرفتن هویت کاربر فعلی از روی توکن (SecurityContext).
 * از این کلاس در همه کنترلرها و سرویس‌ها استفاده می‌کنیم تا کاربر از روی توکن پیدا شود.
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * نام کاربری (username) کاربر لاگین‌شده را برمی‌گرداند.
     */
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName().equals("anonymousUser")) {
            throw new RuntimeException("کاربر لاگین نشده است");
        }
        return authentication.getName();
    }

    /**
     * موجودیت کاربر (User) کاربر لاگین‌شده را از دیتابیس برمی‌گرداند.
     */
    public User getCurrentUser() {
        String username = getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("کاربر با این نام کاربری یافت نشد"));
    }
}
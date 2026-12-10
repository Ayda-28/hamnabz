package com.example.demo.security;

import com.example.demo.common.BusinessException;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * سرویس کمکی برای گرفتن هویت کاربر فعلی از روی توکن (SecurityContext).
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * آیدی عددی کاربر لاگین‌شده را برمی‌گرداند.
     */
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName().equals("anonymousUser")) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "کاربر لاگین نشده است");
        }
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "شناسه کاربر نامعتبر است");
        }
    }

    /**
     * موجودیت کاربر (User) کاربر لاگین‌شده را از دیتابیس برمی‌گرداند.
     */
    public User getCurrentUser() {
        Long userId = getCurrentUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "کاربر با این شناسه یافت نشد"));
    }
}
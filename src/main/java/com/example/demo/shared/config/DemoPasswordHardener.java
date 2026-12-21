package com.example.demo.shared.config;

import com.example.demo.user.User;
import com.example.demo.user.repository.UserRepository;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

// روی سرور عمومی، رمز شناخته‌شده‌ی حساب‌های نمونه را پیش از شروع وب‌سرور عوض می‌کند.
@Component
@Profile("prod")
public class DemoPasswordHardener implements SmartInitializingSingleton {

    // هش مشترک رمز دمو در migrationهای V2 و V5
    private static final String DEMO_HASH =
            "$2a$10$/zxzcA/xv98JBxfT0QPKp.cQBhMYnr.QAbsE0.Nu2ZmFgSGBXyNAC";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String newPassword;

    public DemoPasswordHardener(UserRepository userRepository,
                                PasswordEncoder passwordEncoder,
                                @Value("${app.demo.password}") String newPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.newPassword = newPassword;
    }

    @Override
    public void afterSingletonsInstantiated() {
        List<User> demoUsers = userRepository.findAll().stream()
                .filter(user -> DEMO_HASH.equals(user.getPasswordHash()))
                .toList();
        if (demoUsers.isEmpty()) {
            return;
        }
        if (newPassword.length() < 12 || newPassword.equals("Demo@12345")) {
            throw new IllegalStateException("DEMO_PASSWORD must be set (at least 12 characters)");
        }
        demoUsers.forEach(user -> user.setPasswordHash(passwordEncoder.encode(newPassword)));
        userRepository.saveAll(demoUsers);
    }
}

package com.example.demo.admin.config;

import com.example.demo.user.RoleName;
import com.example.demo.user.User;
import com.example.demo.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
// AdminInitializer: پیکربندی زیرساختی موردنیاز این بخش را تعریف می‌کند.
public class AdminInitializer implements CommandLineRunner {

    // مقادیر حساس و وابسته به محیط باید از تنظیمات بیرونی تأمین شوند.
    private final UserRepository userRepository;
    // تغییر این تنظیمات می‌تواند بر رفتار سراسری برنامه اثر بگذارد.
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername(adminUsername).isEmpty()) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setFirstName("مدیر");
            admin.setLastName("سامانه");
            admin.setRole(RoleName.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
            System.out.println("✅ Admin account created with username: " + adminUsername);
        }
    }
}
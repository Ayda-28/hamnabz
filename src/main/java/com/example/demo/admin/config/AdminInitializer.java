package com.example.demo.admin.config;

import com.example.demo.user.RoleName;
import com.example.demo.user.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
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
            // رمز خالی یا فقط فاصله پذیرفته نمی‌شود (جلوگیری از ساخت مدیر با رمز خالی)
            if (adminPassword == null || adminPassword.isBlank()) {
                throw new IllegalStateException(
                        "admin.password خالی است؛ آن را در application-local.properties "
                                + "یا متغیر ADMIN_PASSWORD تنظیم کنید.");
            }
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

package com.example.demo.shared.security;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
// SecurityBeansConfig: پیکربندی زیرساختی موردنیاز این بخش را تعریف می‌کند.
public class SecurityBeansConfig {

    @Bean
// مقادیر حساس و وابسته به محیط باید از تنظیمات بیرونی تأمین شوند.
// تغییر این تنظیمات می‌تواند بر رفتار سراسری برنامه اثر بگذارد.
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
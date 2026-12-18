package com.example.demo.shared.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "hamnabz - سامانه‌ی نوبت‌دهی متخصصان قلب و عروق",
                version = "1.0",
                description = "مستندات API نسخه‌ی اول. برای endpointهای محافظت‌شده، ابتدا با /api/auth/login توکن بگیرید و در بخش Authorize قرار دهید."
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
// OpenApiConfig: پیکربندی زیرساختی موردنیاز این بخش را تعریف می‌کند.
public class OpenApiConfig {
        // مقادیر حساس و وابسته به محیط باید از تنظیمات بیرونی تأمین شوند.
        // تغییر این تنظیمات می‌تواند بر رفتار سراسری برنامه اثر بگذارد.

}
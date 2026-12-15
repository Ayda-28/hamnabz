package com.example.demo.shared.exception.config;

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
public class OpenApiConfig {
}
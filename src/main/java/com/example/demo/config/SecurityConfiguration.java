package com.example.demo.config;

import com.example.demo.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    public SecurityConfiguration(JwtAuthenticationFilter jwtAuthFilter,
                                 RestAuthenticationEntryPoint restAuthenticationEntryPoint) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.restAuthenticationEntryPoint = restAuthenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(exception -> exception
                        // ۱. بدون توکن یا با توکن باطل/منقضی ← ۴۰۱ (B1-10)
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        // ۲. توکن معتبر ولی نقش اجازه ندارد ← ۴۰۳.
                        // عمداً sendError استفاده نشده: sendError درخواست را به /error هدایت می‌کند
                        // که توکن ندارد و در نتیجه به ۴۰۱ تبدیل می‌شد؛ پاسخ مستقیم نوشته می‌شود.
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"error\":\"شما دسترسی به این بخش ندارید\"}");
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        // ثبت‌نام و ورود برای همه
                        .requestMatchers("/api/auth/register/**", "/api/auth/login").permitAll()
                        // وضعیت نشست: هر کاربر واردشده
                        .requestMatchers("/api/auth/me").authenticated()
                        // فهرست عمومی پزشکان و زمان‌های آزاد
                        .requestMatchers("/api/public/**").permitAll()
                        // مستندات API
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // فایل‌های ایستای فرانت
                        .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/pages/**", "/frontend/**").permitAll()
                        // دسترسی بر اساس نقش
                        .requestMatchers("/api/patients/**").hasRole("PATIENT")
                        .requestMatchers("/api/doctors/**").hasRole("DOCTOR")
                        .requestMatchers("/api/secretaries/**").hasRole("SECRETARY")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // لیست زمان‌های آزاد یک پزشک: هر کاربر واردشده؛ بقیه‌ی /api/slots فقط پزشک و منشی
                        .requestMatchers(HttpMethod.GET, "/api/slots/doctor/*/available").authenticated()
                        .requestMatchers("/api/slots/**").hasAnyRole("DOCTOR", "SECRETARY")
                        .anyRequest().authenticated()
                )
                // پاسخ مستقیم برای ۴۰۱ (بدون ورود) و ۴۰۳ (نقش نامجاز).
                // بدون این بخش، Spring برای خطای امنیتی به /error می‌رود؛ JWT فیلتر آن
                // dispatch را احراز نمی‌کند و پاسخ ۴۰۳ به ۴۰۱ تبدیل می‌شد.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"error\":\"احراز هویت لازم است\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"error\":\"دسترسی غیرمجاز است\"}");
                        }))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.

build();
    }
}
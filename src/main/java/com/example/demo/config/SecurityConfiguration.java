/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.config;

/**
 *
 * @author Parand
 */
import com.example.demo.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfiguration(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // مسیرهای عمومی
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/pages/**", "/Front-end/**").permitAll()

                // مسیرهای مربوط به نقش‌ها
                .requestMatchers("/api/patients/**").hasRole("PATIENT")
                .requestMatchers("/api/doctors/**").hasRole("DOCTOR")
                .requestMatchers("/api/secretaries/**").hasRole("SECRETARY")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // فقط متد GET برای دیدن زمان‌های آزاد یک پزشک، برای بیماران مجاز است
                .requestMatchers(HttpMethod.GET, "/api/slots/doctor/*/available").authenticated()
                
                // بقیه مسیرهای زمان‌ها فقط برای پزشک و منشی
                .requestMatchers("/api/slots/**").hasAnyRole("DOCTOR", "SECRETARY")

                // هر درخواست دیگری نیاز به احراز هویت دارد
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
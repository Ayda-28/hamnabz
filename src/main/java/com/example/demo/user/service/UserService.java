/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.service;

/**
 *
 * @author Parand
 */
import com.example.demo.security.JwtService;
import com.example.demo.user.dto.LoginRequest;
import com.example.demo.user.dto.RegisterRequest;
import com.example.demo.user.entity.PatientProfile;
import com.example.demo.user.entity.User;
import com.example.demo.user.enums.Role;
import com.example.demo.user.repository.PatientProfileRepository;
import com.example.demo.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, 
                       PatientProfileRepository patientProfileRepository, 
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public String registerPatient(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("نام کاربری تکراری است");
        }
        if (request.getNationalCode() != null && userRepository.existsByNationalCode(request.getNationalCode())) {
            throw new RuntimeException("کد ملی تکراری است");
        }

        // ۱. ساخت و ذخیره کاربر
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); 
        user.setPhone(request.getPhone());
        user.setNationalCode(request.getNationalCode());
        user.setRole(Role.PATIENT);
        user.setActive(true);
        user = userRepository.save(user);

        // ۲. ساخت و ذخیره پروفایل بیمار
        PatientProfile patientProfile = new PatientProfile();
        patientProfile.setUser(user);
        patientProfile.setFirstName(request.getFirstName());
        patientProfile.setLastName(request.getLastName());
        patientProfileRepository.save(patientProfile);

        return "ثبت‌نام بیمار با موفقیت انجام شد";
    }

    public String login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("نام کاربری یا رمز عبور اشتباه است"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("نام کاربری یا رمز عبور اشتباه است");
        }

        if (!user.isActive()) {
            throw new RuntimeException("حساب کاربری شما غیرفعال است");
        }

        // ساخت UserDetails برای تولید توکن
        org.springframework.security.core.userdetails.User userDetails = 
            new org.springframework.security.core.userdetails.User(
                user.getUsername(), 
                user.getPassword(), 
                java.util.Collections.emptyList()
            );

        return jwtService.generateToken(userDetails);
    }
}
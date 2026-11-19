/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.example.demo.user.repository;

/**
 *
 * @author Parand
 */
import com.example.demo.user.entity.User;
import com.example.demo.user.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // برای پیدا کردن کاربر هنگام لاگین (با نام کاربری)
    Optional<User> findByUsername(String username);
    
    // برای پیدا کردن کاربر با کد ملی (بیمار)
    Optional<User> findByNationalCode(String nationalCode);
    
    // بررسی وجود نام کاربری (برای جلوگیری از ثبت نام تکراری)
    boolean existsByUsername(String username);
    
    // بررسی وجود کد ملی (برای جلوگیری از ثبت نام تکراری)
    boolean existsByNationalCode(String nationalCode);

    // شمارش کاربران با یک نقش خاص (مثلاً برای آمار ادمین)
    long countByRole(Role role);
}
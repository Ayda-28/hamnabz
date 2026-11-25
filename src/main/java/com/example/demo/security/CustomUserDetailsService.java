/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.security;

/**
 *
 * @author Parand
 */
import com.example.demo.user.entity.User;
import com.example.demo.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Spring Security اسم این متد را Username می‌گذارد، ولی ما با ID کار می‌کنیم
    @Override
    public UserDetails loadUserByUsername(String userIdString) throws UsernameNotFoundException {
        Long userId = Long.parseLong(userIdString);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("کاربر یافت نشد"));

        return new org.springframework.security.core.userdetails.User(
                user.getId().toString(), // در اینجا هم ID را به عنوان username برمی‌گردانیم
                user.getPassword(),
                user.isActive(),
                true, true, true,
                Collections.singletonList(() -> "ROLE_" + user.getRole().name())
        );
    }
}
package com.example.demo.auth.security;

import com.example.demo.user.User;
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

        // B1-4: اعمال deletedAt به همراه active در فیلد enabled
        boolean isEnabled = user.isActive() && user.getDeletedAt() == null;

        return new org.springframework.security.core.userdetails.User(
                user.getId().toString(),
                user.getPasswordHash(),
                isEnabled,
                true, true, true,
                Collections.singletonList(() -> "ROLE_" + user.getRole().name())
        );
    }
}
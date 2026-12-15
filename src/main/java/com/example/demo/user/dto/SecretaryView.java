package com.example.demo.user.dto;

import com.example.demo.user.domain.Secretary;
import java.time.LocalDateTime;

public record SecretaryView(Long id, String fullName, String username, boolean active, LocalDateTime createdAt) {
    public static SecretaryView from(Secretary s) {
        return new SecretaryView(
                s.getId(),
                s.getUser().getFirstName() + " " + s.getUser().getLastName(),
                s.getUser().getUsername(),
                s.getUser().isActive(),
                s.getCreatedAt()
        );
    }
}
package com.example.demo.auth.security;

import com.example.demo.TestData;
import com.example.demo.user.User;
import com.example.demo.user.RoleName;
import com.example.demo.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomUserDetailsServiceTest {

    private final UserRepository repository = mock(UserRepository.class);
    private final CustomUserDetailsService service = new CustomUserDetailsService(repository);

    private User user(boolean active, LocalDateTime deletedAt) {
        User u = TestData.user(5L, "علی", "رحیمی", "09120000005");
        u.setRole(RoleName.DOCTOR);
        u.setPasswordHash("hash");
        u.setActive(active);
        u.setDeletedAt(deletedAt);
        return u;
    }

    @Test
    void activeUser_isEnabled_withRoleAuthority() {
        when(repository.findById(5L)).thenReturn(Optional.of(user(true, null)));

        UserDetails details = service.loadUserByUsername("5");

        assertEquals("5", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR")));
    }

    @Test
    void inactiveUser_isDisabled() {
        when(repository.findById(5L)).thenReturn(Optional.of(user(false, null)));
        assertFalse(service.loadUserByUsername("5").isEnabled());
    }

    @Test
    void softDeletedUser_isDisabled_evenIfStillActive() {
        when(repository.findById(5L)).thenReturn(Optional.of(user(true, LocalDateTime.now().minusDays(1))));
        assertFalse(service.loadUserByUsername("5").isEnabled());
    }

    @Test
    void unknownUser_throwsUsernameNotFound() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("9"));
    }
}

package com.example.demo.repository;

import com.example.demo.entity.User;
import com.example.demo.entity.enums.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByPhone(String phone);

    Optional<User> findByUsernameOrPhone(String username, String phone);

    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);

    long countByRole(RoleName role);
}
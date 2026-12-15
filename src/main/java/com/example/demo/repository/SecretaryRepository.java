package com.example.demo.repository;

import com.example.demo.user.domain.Secretary;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecretaryRepository extends JpaRepository<Secretary, Long> {

    Optional<Secretary> findByUserId(Long userId);

    List<Secretary> findByDoctorId(Long doctorId);
}
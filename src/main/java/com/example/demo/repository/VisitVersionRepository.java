package com.example.demo.repository;

import com.example.demo.entity.VisitVersion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitVersionRepository extends JpaRepository<VisitVersion, Long> {

    List<VisitVersion> findByVisitIdOrderByVersionNoDesc(Long visitId);

    Optional<VisitVersion> findFirstByVisitIdOrderByVersionNoDesc(Long visitId);
}
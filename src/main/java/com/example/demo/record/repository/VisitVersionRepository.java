package com.example.demo.record.repository;

import com.example.demo.record.domain.VisitVersion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitVersionRepository extends JpaRepository<VisitVersion, Long> {

    List<VisitVersion> findByVisitIdOrderByVersionNoDesc(Long visitId);

    Optional<VisitVersion> findFirstByVisitIdOrderByVersionNoDesc(Long visitId);
}
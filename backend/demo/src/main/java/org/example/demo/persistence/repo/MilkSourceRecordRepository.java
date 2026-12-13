package org.example.demo.persistence.repo;

import java.util.Optional;
import org.example.demo.persistence.entity.MilkSourceRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MilkSourceRecordRepository extends JpaRepository<MilkSourceRecordEntity, String> {
    Optional<MilkSourceRecordEntity> findByTraceCode(String traceCode);
    Page<MilkSourceRecordEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}

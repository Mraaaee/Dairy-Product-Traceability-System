package org.example.demo.persistence.repo;

import java.util.Optional;
import org.example.demo.persistence.entity.ProcessingBatchEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessingBatchRepository extends JpaRepository<ProcessingBatchEntity, String> {
    Optional<ProcessingBatchEntity> findByBatchNo(String batchNo);
    Page<ProcessingBatchEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}

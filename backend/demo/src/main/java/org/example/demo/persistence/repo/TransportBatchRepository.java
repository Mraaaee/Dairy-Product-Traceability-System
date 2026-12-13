package org.example.demo.persistence.repo;

import org.example.demo.persistence.entity.TransportBatchEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportBatchRepository extends JpaRepository<TransportBatchEntity, String> {
    Page<TransportBatchEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}

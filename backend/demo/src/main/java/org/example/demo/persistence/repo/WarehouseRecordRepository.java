package org.example.demo.persistence.repo;

import org.example.demo.persistence.entity.WarehouseRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRecordRepository extends JpaRepository<WarehouseRecordEntity, String> {
    Page<WarehouseRecordEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}

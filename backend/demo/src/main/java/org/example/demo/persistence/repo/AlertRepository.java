package org.example.demo.persistence.repo;

import java.util.Optional;
import org.example.demo.persistence.entity.AlertEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<AlertEntity, String> {
    Optional<AlertEntity> findByTypeAndRef(AlertEntity.Type type, String ref);
    Page<AlertEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}

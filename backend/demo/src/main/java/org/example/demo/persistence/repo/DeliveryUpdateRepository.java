package org.example.demo.persistence.repo;

import org.example.demo.persistence.entity.DeliveryUpdateEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryUpdateRepository extends JpaRepository<DeliveryUpdateEntity, String> {
    Page<DeliveryUpdateEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}

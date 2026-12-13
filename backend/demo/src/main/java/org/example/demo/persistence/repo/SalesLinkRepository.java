package org.example.demo.persistence.repo;

import org.example.demo.persistence.entity.SalesLinkEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesLinkRepository extends JpaRepository<SalesLinkEntity, String> {
    Page<SalesLinkEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}

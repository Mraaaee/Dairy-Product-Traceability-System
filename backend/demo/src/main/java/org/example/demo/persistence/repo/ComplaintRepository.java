package org.example.demo.persistence.repo;

import java.util.List;
import org.example.demo.persistence.entity.ComplaintEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ComplaintRepository extends JpaRepository<ComplaintEntity, String> {
    Page<ComplaintEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("select c from ComplaintEntity c where c.traceOrBatch = ?1 order by c.createdAt desc")
    List<ComplaintEntity> findByTraceOrBatchValueOrderByCreatedAtDesc(String traceOrBatch);
}

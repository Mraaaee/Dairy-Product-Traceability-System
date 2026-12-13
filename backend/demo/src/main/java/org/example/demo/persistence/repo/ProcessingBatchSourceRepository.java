package org.example.demo.persistence.repo;

import java.util.List;
import org.example.demo.persistence.entity.ProcessingBatchSourceEntity;
import org.example.demo.persistence.entity.ProcessingBatchSourceKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessingBatchSourceRepository extends JpaRepository<ProcessingBatchSourceEntity, ProcessingBatchSourceKey> {
    List<ProcessingBatchSourceEntity> findByIdProcessingBatchId(String processingBatchId);
}

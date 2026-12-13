package org.example.demo.persistence.entity;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "processing_batch_sources")
public class ProcessingBatchSourceEntity {
    @EmbeddedId
    private ProcessingBatchSourceKey id;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public ProcessingBatchSourceKey getId() {
        return id;
    }

    public void setId(ProcessingBatchSourceKey id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

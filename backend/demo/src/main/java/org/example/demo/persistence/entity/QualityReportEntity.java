package org.example.demo.persistence.entity;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "quality_reports")
public class QualityReportEntity {
    @Id
    @Column(length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processing_batch_id", nullable = false)
    private ProcessingBatchEntity processingBatch;

    @Column(name = "report_name", length = 255)
    private String reportName;

    @Column(name = "microbe_index", length = 64)
    private String microbeIndex;

    @Column(name = "nutrition_index", length = 64)
    private String nutritionIndex;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ProcessingBatchEntity getProcessingBatch() {
        return processingBatch;
    }

    public void setProcessingBatch(ProcessingBatchEntity processingBatch) {
        this.processingBatch = processingBatch;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public String getMicrobeIndex() {
        return microbeIndex;
    }

    public void setMicrobeIndex(String microbeIndex) {
        this.microbeIndex = microbeIndex;
    }

    public String getNutritionIndex() {
        return nutritionIndex;
    }

    public void setNutritionIndex(String nutritionIndex) {
        this.nutritionIndex = nutritionIndex;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

package org.example.demo.persistence.entity;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "processing_batches")
public class ProcessingBatchEntity {
    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "batch_no", nullable = false, length = 64, unique = true)
    private String batchNo;

    @Column(nullable = false, length = 255)
    private String additives;

    @Column(name = "microbe_index", nullable = false, length = 64)
    private String microbeIndex;

    @Column(name = "nutrition_index", nullable = false, length = 64)
    private String nutritionIndex;

    @Column(name = "report_name", length = 255)
    private String reportName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public String getAdditives() {
        return additives;
    }

    public void setAdditives(String additives) {
        this.additives = additives;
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

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

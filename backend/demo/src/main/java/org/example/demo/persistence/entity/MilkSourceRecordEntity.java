package org.example.demo.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "milk_source_records")
public class MilkSourceRecordEntity {
    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "trace_code", nullable = false, length = 78, unique = true)
    private String traceCode;

    @Column(name = "cow_id", nullable = false, length = 64)
    private String cowId;

    @Column(name = "farm_id", nullable = false, length = 64)
    private String farmId;

    @Column(name = "milking_time", nullable = false)
    private LocalDateTime milkingTime;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal fat;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal protein;

    @Column(nullable = false)
    private Integer bacteria;

    @Column(nullable = false)
    private Boolean qualified;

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

    public String getTraceCode() {
        return traceCode;
    }

    public void setTraceCode(String traceCode) {
        this.traceCode = traceCode;
    }

    public String getCowId() {
        return cowId;
    }

    public void setCowId(String cowId) {
        this.cowId = cowId;
    }

    public String getFarmId() {
        return farmId;
    }

    public void setFarmId(String farmId) {
        this.farmId = farmId;
    }

    public LocalDateTime getMilkingTime() {
        return milkingTime;
    }

    public void setMilkingTime(LocalDateTime milkingTime) {
        this.milkingTime = milkingTime;
    }

    public BigDecimal getFat() {
        return fat;
    }

    public void setFat(BigDecimal fat) {
        this.fat = fat;
    }

    public BigDecimal getProtein() {
        return protein;
    }

    public void setProtein(BigDecimal protein) {
        this.protein = protein;
    }

    public Integer getBacteria() {
        return bacteria;
    }

    public void setBacteria(Integer bacteria) {
        this.bacteria = bacteria;
    }

    public Boolean getQualified() {
        return qualified;
    }

    public void setQualified(Boolean qualified) {
        this.qualified = qualified;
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

package org.example.demo.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "transport_batches")
public class TransportBatchEntity {
    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "trace_code", nullable = false, length = 78)
    private String traceCode;

    @Column(name = "cold_chain_temp", nullable = false, precision = 8, scale = 2)
    private BigDecimal coldChainTemp;

    @Column(name = "vehicle_info", nullable = false, length = 255)
    private String vehicleInfo;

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

    public BigDecimal getColdChainTemp() {
        return coldChainTemp;
    }

    public void setColdChainTemp(BigDecimal coldChainTemp) {
        this.coldChainTemp = coldChainTemp;
    }

    public String getVehicleInfo() {
        return vehicleInfo;
    }

    public void setVehicleInfo(String vehicleInfo) {
        this.vehicleInfo = vehicleInfo;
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

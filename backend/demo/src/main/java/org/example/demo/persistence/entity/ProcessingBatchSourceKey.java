package org.example.demo.persistence.entity;

import java.io.Serializable;
import java.util.Objects;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ProcessingBatchSourceKey implements Serializable {
    @Column(name = "processing_batch_id", length = 64)
    private String processingBatchId;

    @Column(name = "trace_code", length = 78)
    private String traceCode;

    public ProcessingBatchSourceKey() {}

    public String getProcessingBatchId() {
        return processingBatchId;
    }

    public void setProcessingBatchId(String processingBatchId) {
        this.processingBatchId = processingBatchId;
    }

    public String getTraceCode() {
        return traceCode;
    }

    public void setTraceCode(String traceCode) {
        this.traceCode = traceCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProcessingBatchSourceKey that = (ProcessingBatchSourceKey) o;
        return Objects.equals(processingBatchId, that.processingBatchId) && Objects.equals(traceCode, that.traceCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(processingBatchId, traceCode);
    }
}

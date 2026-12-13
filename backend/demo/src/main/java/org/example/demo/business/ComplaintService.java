package org.example.demo.business;

import java.time.LocalDateTime;
import org.example.demo.persistence.entity.ComplaintEntity;
import org.example.demo.persistence.entity.ComplaintStatusLogEntity;
import org.example.demo.persistence.entity.UserEntity;
import org.example.demo.persistence.repo.ComplaintRepository;
import org.example.demo.persistence.repo.ComplaintStatusLogRepository;
import org.example.demo.util.IdUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final ComplaintStatusLogRepository logRepository;

    public ComplaintService(
        ComplaintRepository complaintRepository,
        ComplaintStatusLogRepository logRepository
    ) {
        this.complaintRepository = complaintRepository;
        this.logRepository = logRepository;
    }

    @Transactional
    public ComplaintEntity create(String traceOrBatch, String content, UserEntity reporter) {
        String ref = traceOrBatch == null ? "" : traceOrBatch.trim();
        if (ref.isEmpty()) throw new IllegalArgumentException("请输入溯源码或批次号");
        String c = content == null ? "" : content.trim();
        if (c.isEmpty()) throw new IllegalArgumentException("请输入投诉内容");

        LocalDateTime now = LocalDateTime.now();
        ComplaintEntity entity = new ComplaintEntity();
        entity.setId(IdUtil.newId());
        entity.setTraceOrBatch(ref);
        entity.setContent(c);
        entity.setStatus(ComplaintEntity.Status.待处理);
        entity.setReporterUser(reporter);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        complaintRepository.save(entity);
        return entity;
    }

    public Page<ComplaintEntity> page(Pageable pageable) {
        return complaintRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public ComplaintEntity updateStatus(String id, ComplaintEntity.Status newStatus, UserEntity byUser) {
        ComplaintEntity entity = complaintRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("投诉不存在"));
        ComplaintEntity.Status old = entity.getStatus();
        if (old == newStatus) return entity;
        entity.setStatus(newStatus);
        entity.setUpdatedAt(LocalDateTime.now());
        complaintRepository.save(entity);

        ComplaintStatusLogEntity log = new ComplaintStatusLogEntity();
        log.setComplaint(entity);
        log.setOldStatus(old);
        log.setNewStatus(newStatus);
        log.setChangedByUser(byUser);
        log.setChangedAt(LocalDateTime.now());
        logRepository.save(log);
        return entity;
    }
}

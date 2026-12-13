package org.example.demo.business;

import java.time.LocalDateTime;
import org.example.demo.persistence.entity.AlertEntity;
import org.example.demo.persistence.entity.UserEntity;
import org.example.demo.persistence.repo.AlertRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertService {
    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public Page<AlertEntity> page(Pageable pageable) {
        return alertRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public AlertEntity resolve(String id, UserEntity byUser) {
        AlertEntity a = alertRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("预警不存在"));
        if (Boolean.TRUE.equals(a.getResolved())) return a;
        a.setResolved(true);
        a.setResolvedAt(LocalDateTime.now());
        a.setResolvedByUser(byUser);
        a.setUpdatedAt(LocalDateTime.now());
        return alertRepository.save(a);
    }
}

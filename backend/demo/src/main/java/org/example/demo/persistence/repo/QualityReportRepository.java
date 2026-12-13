package org.example.demo.persistence.repo;

import org.example.demo.persistence.entity.QualityReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QualityReportRepository extends JpaRepository<QualityReportEntity, String> {}

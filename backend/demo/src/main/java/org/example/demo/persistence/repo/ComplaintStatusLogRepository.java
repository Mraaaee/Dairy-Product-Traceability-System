package org.example.demo.persistence.repo;

import org.example.demo.persistence.entity.ComplaintStatusLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintStatusLogRepository extends JpaRepository<ComplaintStatusLogEntity, Long> {}

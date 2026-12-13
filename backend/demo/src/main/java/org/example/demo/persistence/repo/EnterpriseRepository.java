package org.example.demo.persistence.repo;

import java.util.Optional;
import org.example.demo.persistence.entity.EnterpriseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnterpriseRepository extends JpaRepository<EnterpriseEntity, String> {
    Optional<EnterpriseEntity> findByName(String name);
}

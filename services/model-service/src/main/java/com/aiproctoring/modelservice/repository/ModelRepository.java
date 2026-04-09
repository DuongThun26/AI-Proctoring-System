package com.aiproctoring.modelservice.repository;

import com.aiproctoring.modelservice.entity.ModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ModelRepository extends JpaRepository<ModelEntity, UUID> {
}

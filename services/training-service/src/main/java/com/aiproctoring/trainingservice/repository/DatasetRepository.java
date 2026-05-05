package com.aiproctoring.trainingservice.repository;

import com.aiproctoring.trainingservice.entity.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DatasetRepository extends JpaRepository<Dataset, UUID> {
    Optional<Dataset> findByName(String name);
}
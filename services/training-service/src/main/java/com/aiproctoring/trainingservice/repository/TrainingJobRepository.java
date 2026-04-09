package com.aiproctoring.trainingservice.repository;

import com.aiproctoring.trainingservice.entity.TrainingJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TrainingJobRepository extends JpaRepository<TrainingJob, UUID> {
}
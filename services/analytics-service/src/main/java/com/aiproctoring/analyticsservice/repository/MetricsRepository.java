package com.aiproctoring.analyticsservice.repository;

import com.aiproctoring.analyticsservice.entity.Metrics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MetricsRepository extends JpaRepository<Metrics, UUID> {

    List<Metrics> findAllByModelId(UUID modelId);

    Page<Metrics> findAllByAccuracyGreaterThanEqual(Float minAccuracy, Pageable pageable);

    Page<Metrics> findAll(Pageable pageable);

    @Query("SELECT m FROM Metrics m WHERE (:minAccuracy IS NULL OR m.accuracy >= :minAccuracy)")
    Page<Metrics> findAllWithFilter(@Param("minAccuracy") Float minAccuracy, Pageable pageable);

    @Query("SELECT AVG(m.accuracy) FROM Metrics m")
    Double findAverageAccuracy();

    @Query("SELECT COUNT(DISTINCT m.modelId) FROM Metrics m")
    Long countDistinctModels();

    @Query("SELECT m FROM Metrics m ORDER BY m.accuracy DESC")
    List<Metrics> findTopModelsByAccuracy(Pageable pageable);

    @Query("SELECT m FROM Metrics m ORDER BY m.createdAt ASC")
    List<Metrics> findAllOrderByCreatedAt();
}

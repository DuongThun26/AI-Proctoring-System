package com.aiproctoring.modelservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "models")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModelStatus status;

    @Column(nullable = false)
    private Float accuracy;

    private Float precision;

    private Float recall;

    private Float f1Score;

    @Column(length = 5000)
    private String confusionMatrix;

    @Column(length = 5000)
    private String metricsSnapshot;

    private Float trainAccuracy;

    private Float valAccuracy;

    private Float testAccuracy;

    private Float realWorldAccuracy;

    private Integer inferenceTimeMs;

    private Integer parametersCount;

    private Float fps;

    @Column(nullable = false)
    private String filePath;

    @Enumerated(EnumType.STRING)
    private ModelTaskType taskType;

    private String framework;

    private String artifactPath;

    @Column(length = 2000)
    private String labels;

    private String datasetVersion;

    private UUID trainingJobId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }
}

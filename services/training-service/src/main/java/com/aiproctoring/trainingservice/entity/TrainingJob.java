package com.aiproctoring.trainingservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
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
@Table(name = "training_jobs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainingJob {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID modelId;

    @Column(nullable = false)
    private String datasetPath;

    private UUID datasetId;

    private Integer epochs;

    private Integer batchSize;

    private Float learningRate;

    private Float trainSplit;

    @Lob
    private String configJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrainingStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModelType modelType;

    private Instant startedAt;
    private Instant finishedAt;
    private Float accuracy;
    private Float loss;

    @Column(nullable = false)
    private Integer progress;

    @Column(nullable = false)
    private Boolean stopRequested;

    @Lob
    private String logs;

    @PrePersist
    public void beforeSave() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (progress == null) {
            progress = 0;
        }
        if (stopRequested == null) {
            stopRequested = false;
        }
        if (epochs == null) {
            epochs = 10;
        }
        if (batchSize == null) {
            batchSize = 16;
        }
        if (learningRate == null) {
            learningRate = 0.001f;
        }
        if (trainSplit == null) {
            trainSplit = 0.8f;
        }
    }
}
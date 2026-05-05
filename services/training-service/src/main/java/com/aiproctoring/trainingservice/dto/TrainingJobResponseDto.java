package com.aiproctoring.trainingservice.dto;

import com.aiproctoring.trainingservice.entity.ModelType;
import com.aiproctoring.trainingservice.entity.TrainingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class TrainingJobResponseDto {
    private final UUID id;
    private final UUID modelId;
    private final String datasetPath;
    private final UUID datasetId;
    private final ModelType modelType;
    private final Integer epochs;
    private final Integer batchSize;
    private final Float learningRate;
    private final Float trainSplit;
    private final String configJson;
    private final TrainingStatus status;
    private final Instant startedAt;
    private final Instant finishedAt;
    private final Float accuracy;
    private final Float loss;
    private final Integer progress;
}
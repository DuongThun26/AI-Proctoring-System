package com.aiproctoring.trainingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class TrainerRuntimeRequestDto {
    private final UUID trainingJobId;
    private final String datasetPath;
    private final String modelType;
    private final Integer epochs;
    private final Integer batchSize;
    private final Float learningRate;
    private final Float trainSplit;
    private final String configJson;
}
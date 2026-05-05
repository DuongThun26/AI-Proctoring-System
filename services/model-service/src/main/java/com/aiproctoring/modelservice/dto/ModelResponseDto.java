package com.aiproctoring.modelservice.dto;

import com.aiproctoring.modelservice.entity.ModelStatus;
import com.aiproctoring.modelservice.entity.ModelTaskType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelResponseDto {

    private UUID id;
    private String name;
    private String version;
    private ModelStatus status;
    private Float accuracy;
    private Float precision;
    private Float recall;
    private Float f1Score;
    private String confusionMatrix;
    private String metricsSnapshot;
    private Float trainAccuracy;
    private Float valAccuracy;
    private Float testAccuracy;
    private Float realWorldAccuracy;
    private Integer inferenceTimeMs;
    private Integer parametersCount;
    private Float fps;
    private String filePath;
    private ModelTaskType taskType;
    private String framework;
    private String artifactPath;
    private String labels;
    private String datasetVersion;
    private UUID trainingJobId;
    private Instant createdAt;
}

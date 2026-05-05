package com.aiproctoring.modelservice.dto;

import com.aiproctoring.modelservice.entity.ModelStatus;
import com.aiproctoring.modelservice.entity.ModelTaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelRequestDto {

    @NotBlank(message = "name must not be blank")
    private String name;

    @NotBlank(message = "version must not be blank")
    private String version;

    @NotNull(message = "status is required")
    private ModelStatus status;

    @NotNull(message = "accuracy is required")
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

    @NotBlank(message = "filePath must not be blank")
    private String filePath;

    private ModelTaskType taskType;

    private String framework;

    private String artifactPath;

    private String labels;

    private String datasetVersion;

    private java.util.UUID trainingJobId;
}

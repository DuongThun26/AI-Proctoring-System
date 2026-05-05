package com.aiproctoring.trainingservice.dto;

import com.aiproctoring.trainingservice.entity.ModelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartTrainingRequestDto {

    @NotNull(message = "modelId is required")
    private UUID modelId;

    @NotBlank(message = "datasetPath is required")
    private String datasetPath;

    @NotNull(message = "modelType is required")
    private ModelType modelType;

    private UUID datasetId;

    private Integer epochs;

    private Integer batchSize;

    private Float learningRate;

    private Float trainSplit;

    private String configJson;
}
package com.aiproctoring.analyticsservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
public class MetricsRequestDto {

    @NotNull(message = "modelId is required")
    private UUID modelId;

    @NotNull(message = "accuracy is required")
    @DecimalMin(value = "0.0", message = "accuracy must be between 0 and 1")
    @DecimalMax(value = "1.0", message = "accuracy must be between 0 and 1")
    private Float accuracy;

    @NotNull(message = "precision is required")
    @DecimalMin(value = "0.0", message = "precision must be between 0 and 1")
    @DecimalMax(value = "1.0", message = "precision must be between 0 and 1")
    private Float precision;

    @NotNull(message = "recall is required")
    @DecimalMin(value = "0.0", message = "recall must be between 0 and 1")
    @DecimalMax(value = "1.0", message = "recall must be between 0 and 1")
    private Float recall;

    @NotNull(message = "loss is required")
    @DecimalMin(value = "0.0", message = "loss must be >= 0")
    private Float loss;

    @DecimalMin(value = "0.0", message = "f1Score must be between 0 and 1")
    @DecimalMax(value = "1.0", message = "f1Score must be between 0 and 1")
    private Float f1Score;
}

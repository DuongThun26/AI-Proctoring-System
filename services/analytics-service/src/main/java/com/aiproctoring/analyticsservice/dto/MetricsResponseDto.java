package com.aiproctoring.analyticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class MetricsResponseDto {
    private final UUID id;
    private final UUID modelId;
    private final Float accuracy;
    private final Float precision;
    private final Float recall;
    private final Float loss;
    private final Float f1Score;
    private final Instant createdAt;
}

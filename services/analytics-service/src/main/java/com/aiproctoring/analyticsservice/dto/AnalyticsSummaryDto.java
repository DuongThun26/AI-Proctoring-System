package com.aiproctoring.analyticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class AnalyticsSummaryDto {
    private final Long totalModelsTrained;
    private final Double averageAccuracy;
    private final UUID bestModelId;
    private final Float bestModelAccuracy;
}

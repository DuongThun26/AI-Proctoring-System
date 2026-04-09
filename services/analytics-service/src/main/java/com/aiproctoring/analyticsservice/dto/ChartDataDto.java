package com.aiproctoring.analyticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class ChartDataDto {
    private final List<String> labels;
    private final List<Float> accuracyValues;
    private final List<Float> lossValues;
    private final List<Float> precisionValues;
    private final List<Float> recallValues;
    private final List<Instant> timestamps;
}

package com.aiproctoring.analyticsservice.service;

import com.aiproctoring.analyticsservice.dto.AnalyticsSummaryDto;
import com.aiproctoring.analyticsservice.dto.ChartDataDto;
import com.aiproctoring.analyticsservice.dto.MetricsRequestDto;
import com.aiproctoring.analyticsservice.dto.MetricsResponseDto;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface AnalyticsService {

    MetricsResponseDto saveMetrics(MetricsRequestDto request);

    List<MetricsResponseDto> getMetricsByModelId(UUID modelId);

    Page<MetricsResponseDto> getAllMetrics(int page, int size, Float minAccuracy);

    void deleteMetrics(UUID id);

    AnalyticsSummaryDto getSummary();

    List<MetricsResponseDto> getTopModels(int limit);

    ChartDataDto getChartData();
}

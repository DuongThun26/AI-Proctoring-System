package com.aiproctoring.analyticsservice.service;

import com.aiproctoring.analyticsservice.dto.AnalyticsSummaryDto;
import com.aiproctoring.analyticsservice.dto.ChartDataDto;
import com.aiproctoring.analyticsservice.dto.MetricsRequestDto;
import com.aiproctoring.analyticsservice.dto.MetricsResponseDto;
import com.aiproctoring.analyticsservice.entity.Metrics;
import com.aiproctoring.analyticsservice.exception.ResourceNotFoundException;
import com.aiproctoring.analyticsservice.repository.MetricsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceImplTest {

    @Mock
    private MetricsRepository metricsRepository;

    @InjectMocks
    private AnalyticsServiceImpl analyticsService;

    private UUID metricsId;
    private UUID modelId;
    private Metrics sampleMetrics;

    @BeforeEach
    void setUp() {
        metricsId = UUID.randomUUID();
        modelId = UUID.randomUUID();
        sampleMetrics = Metrics.builder()
                .id(metricsId)
                .modelId(modelId)
                .accuracy(0.92f)
                .precision(0.89f)
                .recall(0.91f)
                .loss(0.08f)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void shouldSaveMetrics() {
        MetricsRequestDto request = MetricsRequestDto.builder()
                .modelId(modelId)
                .accuracy(0.92f)
                .precision(0.89f)
                .recall(0.91f)
                .loss(0.08f)
                .build();

        when(metricsRepository.save(any(Metrics.class))).thenReturn(sampleMetrics);

        MetricsResponseDto result = analyticsService.saveMetrics(request);

        assertEquals(metricsId, result.getId());
        assertEquals(0.92f, result.getAccuracy());
        verify(metricsRepository, times(1)).save(any(Metrics.class));
    }

    @Test
    void shouldGetMetricsByModelId() {
        when(metricsRepository.findAllByModelId(modelId)).thenReturn(List.of(sampleMetrics));

        List<MetricsResponseDto> results = analyticsService.getMetricsByModelId(modelId);

        assertEquals(1, results.size());
        assertEquals(modelId, results.get(0).getModelId());
    }

    @Test
    void shouldThrowWhenNoMetricsForModel() {
        when(metricsRepository.findAllByModelId(modelId)).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> analyticsService.getMetricsByModelId(modelId));
    }

    @Test
    void shouldGetAllMetricsPaginated() {
        when(metricsRepository.findAllWithFilter(any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleMetrics)));

        Page<MetricsResponseDto> result = analyticsService.getAllMetrics(0, 10, null);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void shouldDeleteMetrics() {
        when(metricsRepository.findById(metricsId)).thenReturn(Optional.of(sampleMetrics));

        analyticsService.deleteMetrics(metricsId);

        verify(metricsRepository, times(1)).delete(sampleMetrics);
    }

    @Test
    void shouldThrowWhenDeleteNotFound() {
        when(metricsRepository.findById(metricsId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> analyticsService.deleteMetrics(metricsId));
    }

    @Test
    void shouldGetSummary() {
        when(metricsRepository.countDistinctModels()).thenReturn(3L);
        when(metricsRepository.findAverageAccuracy()).thenReturn(0.90);
        when(metricsRepository.findTopModelsByAccuracy(any(Pageable.class))).thenReturn(List.of(sampleMetrics));

        AnalyticsSummaryDto summary = analyticsService.getSummary();

        assertEquals(3L, summary.getTotalModelsTrained());
        assertEquals(0.90, summary.getAverageAccuracy());
        assertEquals(modelId, summary.getBestModelId());
    }

    @Test
    void shouldGetTopModels() {
        when(metricsRepository.findTopModelsByAccuracy(any(Pageable.class))).thenReturn(List.of(sampleMetrics));

        List<MetricsResponseDto> top = analyticsService.getTopModels(5);

        assertEquals(1, top.size());
        assertEquals(0.92f, top.get(0).getAccuracy());
    }

    @Test
    void shouldGetChartData() {
        when(metricsRepository.findAllOrderByCreatedAt()).thenReturn(List.of(sampleMetrics));

        ChartDataDto chart = analyticsService.getChartData();

        assertNotNull(chart);
        assertEquals(1, chart.getLabels().size());
        assertEquals(0.92f, chart.getAccuracyValues().get(0));
    }
}

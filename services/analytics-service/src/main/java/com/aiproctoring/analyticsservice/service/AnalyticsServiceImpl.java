package com.aiproctoring.analyticsservice.service;

import com.aiproctoring.analyticsservice.dto.AnalyticsSummaryDto;
import com.aiproctoring.analyticsservice.dto.ChartDataDto;
import com.aiproctoring.analyticsservice.dto.MetricsRequestDto;
import com.aiproctoring.analyticsservice.dto.MetricsResponseDto;
import com.aiproctoring.analyticsservice.entity.Metrics;
import com.aiproctoring.analyticsservice.exception.ResourceNotFoundException;
import com.aiproctoring.analyticsservice.repository.MetricsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final MetricsRepository metricsRepository;

    @Override
    @CacheEvict(value = "modelMetrics", key = "#request.modelId")
    public MetricsResponseDto saveMetrics(MetricsRequestDto request) {
        Metrics metrics = Metrics.builder()
                .modelId(request.getModelId())
                .accuracy(request.getAccuracy())
                .precision(request.getPrecision())
                .recall(request.getRecall())
                .loss(request.getLoss())
            .f1Score(request.getF1Score())
                .build();

        return toResponse(metricsRepository.save(metrics));
    }

    @Override
    @Cacheable(value = "modelMetrics", key = "#modelId")
    public List<MetricsResponseDto> getMetricsByModelId(UUID modelId) {
        List<Metrics> results = metricsRepository.findAllByModelId(modelId);
        if (results.isEmpty()) {
            throw new ResourceNotFoundException("No metrics found for model: " + modelId);
        }
        return results.stream().map(this::toResponse).toList();
    }

    @Override
    public Page<MetricsResponseDto> getAllMetrics(int page, int size, Float minAccuracy) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Metrics> resultPage = metricsRepository.findAllWithFilter(minAccuracy, pageable);
        return resultPage.map(this::toResponse);
    }

    @Override
    @CacheEvict(value = "modelMetrics", allEntries = true)
    public void deleteMetrics(UUID id) {
        Metrics metrics = metricsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Metrics not found: " + id));
        metricsRepository.delete(metrics);
    }

    @Override
    public AnalyticsSummaryDto getSummary() {
        Long totalModels = metricsRepository.countDistinctModels();
        Double avgAccuracy = metricsRepository.findAverageAccuracy();

        List<Metrics> top = metricsRepository.findTopModelsByAccuracy(PageRequest.of(0, 1));
        UUID bestModelId = top.isEmpty() ? null : top.get(0).getModelId();
        Float bestAccuracy = top.isEmpty() ? null : top.get(0).getAccuracy();

        return AnalyticsSummaryDto.builder()
                .totalModelsTrained(totalModels == null ? 0L : totalModels)
                .averageAccuracy(avgAccuracy)
                .bestModelId(bestModelId)
                .bestModelAccuracy(bestAccuracy)
                .build();
    }

    @Override
    public List<MetricsResponseDto> getTopModels(int limit) {
        return metricsRepository
                .findTopModelsByAccuracy(PageRequest.of(0, limit))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ChartDataDto getChartData() {
        List<Metrics> all = metricsRepository.findAllOrderByCreatedAt();

        List<String> labels = all.stream()
                .map(m -> m.getModelId().toString().substring(0, 8))
                .toList();

        return ChartDataDto.builder()
                .labels(labels)
                .accuracyValues(all.stream().map(Metrics::getAccuracy).toList())
                .lossValues(all.stream().map(Metrics::getLoss).toList())
                .precisionValues(all.stream().map(Metrics::getPrecision).toList())
                .recallValues(all.stream().map(Metrics::getRecall).toList())
                .timestamps(all.stream().map(Metrics::getCreatedAt).toList())
                .build();
    }

    private MetricsResponseDto toResponse(Metrics m) {
        return MetricsResponseDto.builder()
                .id(m.getId())
                .modelId(m.getModelId())
                .accuracy(m.getAccuracy())
                .precision(m.getPrecision())
                .recall(m.getRecall())
                .loss(m.getLoss())
                .f1Score(m.getF1Score())
                .createdAt(m.getCreatedAt())
                .build();
    }
}

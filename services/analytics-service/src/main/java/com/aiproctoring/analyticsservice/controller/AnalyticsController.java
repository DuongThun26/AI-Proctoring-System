package com.aiproctoring.analyticsservice.controller;

import com.aiproctoring.analyticsservice.dto.AnalyticsSummaryDto;
import com.aiproctoring.analyticsservice.dto.ChartDataDto;
import com.aiproctoring.analyticsservice.dto.MetricsRequestDto;
import com.aiproctoring.analyticsservice.dto.MetricsResponseDto;
import com.aiproctoring.analyticsservice.service.AnalyticsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @PostMapping
    public ResponseEntity<MetricsResponseDto> saveMetrics(@Valid @RequestBody MetricsRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(analyticsService.saveMetrics(request));
    }

    @GetMapping
    public ResponseEntity<Page<MetricsResponseDto>> getAllMetrics(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Float minAccuracy) {
        return ResponseEntity.ok(analyticsService.getAllMetrics(page, size, minAccuracy));
    }

    @GetMapping("/models/{modelId}")
    public ResponseEntity<List<MetricsResponseDto>> getMetricsByModelId(@PathVariable UUID modelId) {
        return ResponseEntity.ok(analyticsService.getMetricsByModelId(modelId));
    }

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDto> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/top-models")
    public ResponseEntity<List<MetricsResponseDto>> getTopModels(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopModels(limit));
    }

    @GetMapping("/chart-data")
    public ResponseEntity<ChartDataDto> getChartData() {
        return ResponseEntity.ok(analyticsService.getChartData());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMetrics(@PathVariable UUID id) {
        analyticsService.deleteMetrics(id);
        return ResponseEntity.noContent().build();
    }
}

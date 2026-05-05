package com.aiproctoring.modelservice.service;

import com.aiproctoring.modelservice.dto.ModelRequestDto;
import com.aiproctoring.modelservice.dto.ModelResponseDto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ModelService {
    List<ModelResponseDto> getAllModels();

    ModelResponseDto getModelById(UUID id);

    ModelResponseDto createModel(ModelRequestDto request);

    ModelResponseDto updateModel(UUID id, ModelRequestDto request);

    void deleteModel(UUID id);

    Map<String, Object> getAnalyticsByType();

    Map<String, Object> getPerformanceMetrics();
}

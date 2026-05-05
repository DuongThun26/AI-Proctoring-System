package com.aiproctoring.modelservice.service;

import com.aiproctoring.modelservice.dto.ModelRequestDto;
import com.aiproctoring.modelservice.dto.ModelResponseDto;
import com.aiproctoring.modelservice.entity.ModelEntity;
import com.aiproctoring.modelservice.exception.ResourceNotFoundException;
import com.aiproctoring.modelservice.repository.ModelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModelServiceImpl implements ModelService {

    private final ModelRepository modelRepository;

    @Override
    public List<ModelResponseDto> getAllModels() {
        return modelRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ModelResponseDto getModelById(UUID id) {
        ModelEntity model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));
        return toResponse(model);
    }

    @Override
    public ModelResponseDto createModel(ModelRequestDto request) {
        ModelEntity model = ModelEntity.builder()
                .name(request.getName())
                .version(request.getVersion())
                .status(request.getStatus())
                .accuracy(request.getAccuracy())
                .precision(request.getPrecision())
                .recall(request.getRecall())
                .f1Score(request.getF1Score())
                .confusionMatrix(request.getConfusionMatrix())
                .metricsSnapshot(request.getMetricsSnapshot())
                .trainAccuracy(request.getTrainAccuracy())
                .valAccuracy(request.getValAccuracy())
                .testAccuracy(request.getTestAccuracy())
                .realWorldAccuracy(request.getRealWorldAccuracy())
                .inferenceTimeMs(request.getInferenceTimeMs())
                .parametersCount(request.getParametersCount())
                .fps(request.getFps())
                .filePath(request.getFilePath())
                .taskType(request.getTaskType())
                .framework(request.getFramework())
                .artifactPath(request.getArtifactPath())
                .labels(request.getLabels())
                .datasetVersion(request.getDatasetVersion())
                .trainingJobId(request.getTrainingJobId())
                .build();

        return toResponse(modelRepository.save(model));
    }

    @Override
    public ModelResponseDto updateModel(UUID id, ModelRequestDto request) {
        ModelEntity model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));

        model.setName(request.getName());
        model.setVersion(request.getVersion());
        model.setStatus(request.getStatus());
        model.setAccuracy(request.getAccuracy());
        model.setPrecision(request.getPrecision());
        model.setRecall(request.getRecall());
        model.setF1Score(request.getF1Score());
        model.setConfusionMatrix(request.getConfusionMatrix());
        model.setMetricsSnapshot(request.getMetricsSnapshot());
        model.setTrainAccuracy(request.getTrainAccuracy());
        model.setValAccuracy(request.getValAccuracy());
        model.setTestAccuracy(request.getTestAccuracy());
        model.setRealWorldAccuracy(request.getRealWorldAccuracy());
        model.setInferenceTimeMs(request.getInferenceTimeMs());
        model.setParametersCount(request.getParametersCount());
        model.setFps(request.getFps());
        model.setFilePath(request.getFilePath());
        model.setTaskType(request.getTaskType());
        model.setFramework(request.getFramework());
        model.setArtifactPath(request.getArtifactPath());
        model.setLabels(request.getLabels());
        model.setDatasetVersion(request.getDatasetVersion());
        model.setTrainingJobId(request.getTrainingJobId());

        return toResponse(modelRepository.save(model));
    }

    @Override
    public void deleteModel(UUID id) {
        ModelEntity model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));
        modelRepository.delete(model);
    }

    @Override
    public Map<String, Object> getAnalyticsByType() {
        List<ModelEntity> models = modelRepository.findAll();
        Map<String, Object> analytics = new LinkedHashMap<>();

        // Group by TaskType
        Map<String, List<ModelEntity>> groupedByType = models.stream()
                .collect(Collectors.groupingBy(m -> m.getTaskType() != null ? m.getTaskType().toString() : "UNKNOWN"));

        groupedByType.forEach((type, typeModels) -> {
            Map<String, Object> typeMetrics = new LinkedHashMap<>();
            typeMetrics.put("count", typeModels.size());
            typeMetrics.put("avgAccuracy", typeModels.stream()
                    .filter(m -> m.getAccuracy() != null)
                    .mapToDouble(m -> m.getAccuracy().doubleValue())
                    .average()
                    .orElse(0.0));
            typeMetrics.put("avgPrecision", typeModels.stream()
                    .filter(m -> m.getPrecision() != null)
                    .mapToDouble(m -> m.getPrecision().doubleValue())
                    .average()
                    .orElse(0.0));
            typeMetrics.put("avgRecall", typeModels.stream()
                    .filter(m -> m.getRecall() != null)
                    .mapToDouble(m -> m.getRecall().doubleValue())
                    .average()
                    .orElse(0.0));
            typeMetrics.put("models", typeModels.stream()
                    .map(this::toResponse)
                    .toList());
            analytics.put(type, typeMetrics);
        });

        return analytics;
    }

    @Override
    public Map<String, Object> getPerformanceMetrics() {
        List<ModelEntity> models = modelRepository.findAll();
        Map<String, Object> performance = new LinkedHashMap<>();

        performance.put("totalModels", models.size());
        performance.put("overallAvgAccuracy", models.stream()
                .filter(m -> m.getAccuracy() != null)
                .mapToDouble(m -> m.getAccuracy().doubleValue())
                .average()
                .orElse(0.0));
        performance.put("overallAvgPrecision", models.stream()
                .filter(m -> m.getPrecision() != null)
                .mapToDouble(m -> m.getPrecision().doubleValue())
                .average()
                .orElse(0.0));
        performance.put("overallAvgRecall", models.stream()
                .filter(m -> m.getRecall() != null)
                .mapToDouble(m -> m.getRecall().doubleValue())
                .average()
                .orElse(0.0));
        performance.put("overallAvgF1Score", models.stream()
                .filter(m -> m.getF1Score() != null)
                .mapToDouble(m -> m.getF1Score().doubleValue())
                .average()
                .orElse(0.0));

        // Best model by accuracy
        models.stream()
                .filter(m -> m.getAccuracy() != null)
                .max((a, b) -> Float.compare(a.getAccuracy(), b.getAccuracy()))
                .ifPresent(best -> performance.put("bestModel", Map.of(
                        "name", best.getName(),
                        "accuracy", best.getAccuracy(),
                        "type", best.getTaskType()
                )));

        performance.put("models", models.stream()
                .map(this::toResponse)
                .toList());

        return performance;
    }

    private ModelResponseDto toResponse(ModelEntity model) {
        return ModelResponseDto.builder()
                .id(model.getId())
                .name(model.getName())
                .version(model.getVersion())
                .status(model.getStatus())
                .accuracy(model.getAccuracy())
                .precision(model.getPrecision())
                .recall(model.getRecall())
                .f1Score(model.getF1Score())
                .confusionMatrix(model.getConfusionMatrix())
                .metricsSnapshot(model.getMetricsSnapshot())
                .trainAccuracy(model.getTrainAccuracy())
                .valAccuracy(model.getValAccuracy())
                .testAccuracy(model.getTestAccuracy())
                .realWorldAccuracy(model.getRealWorldAccuracy())
                .inferenceTimeMs(model.getInferenceTimeMs())
                .parametersCount(model.getParametersCount())
                .fps(model.getFps())
                .filePath(model.getFilePath())
                .taskType(model.getTaskType())
                .framework(model.getFramework())
                .artifactPath(model.getArtifactPath())
                .labels(model.getLabels())
                .datasetVersion(model.getDatasetVersion())
                .trainingJobId(model.getTrainingJobId())
                .createdAt(model.getCreatedAt())
                .build();
    }
}

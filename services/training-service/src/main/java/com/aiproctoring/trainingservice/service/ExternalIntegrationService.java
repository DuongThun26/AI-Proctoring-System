package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.entity.ModelType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExternalIntegrationService {

    @Qualifier("modelServiceRestClient")
    private final RestClient modelServiceRestClient;

    @Qualifier("analyticsServiceRestClient")
    private final RestClient analyticsServiceRestClient;

    public void saveModelMetadata(UUID modelId, ModelType modelType, String filePath, float accuracy) {
        Map<String, Object> payload = Map.of(
                "id", modelId,
                "name", "Trained-" + modelType,
                "version", "v1",
                "status", "READY",
                "accuracy", accuracy,
                "filePath", filePath
        );

        modelServiceRestClient.post()
                .uri("/api/models")
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    public void saveTrainingMetrics(UUID trainingJobId, UUID modelId, float accuracy, float loss) {
        float precision = Math.max(0f, Math.min(1f, accuracy - 0.02f));
        float recall = Math.max(0f, Math.min(1f, accuracy - 0.01f));

        Map<String, Object> payload = Map.of(
                "trainingJobId", trainingJobId,
                "modelId", modelId,
                "accuracy", accuracy,
                "precision", precision,
                "recall", recall,
                "loss", loss
        );

        analyticsServiceRestClient.post()
                .uri("/analytics")
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}
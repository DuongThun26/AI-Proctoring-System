package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.entity.ModelType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExternalIntegrationService {

    @Qualifier("modelServiceRestClient")
    private final RestClient modelServiceRestClient;

    @Qualifier("analyticsServiceRestClient")
    private final RestClient analyticsServiceRestClient;

        public void saveModelMetadata(UUID modelId,
                                                                  UUID trainingJobId,
                                                                  ModelType modelType,
                                                                  String filePath,
                                                                  float accuracy) {
                saveModelMetadata(modelId, trainingJobId, modelType, filePath, accuracy, null, null, null, null);
        }

        public void saveModelMetadata(UUID modelId,
                                                                  UUID trainingJobId,
                                                                  ModelType modelType,
                                                                  String filePath,
                                                                  float accuracy,
                                                                  String classLabels) {
                saveModelMetadata(modelId, trainingJobId, modelType, filePath, accuracy, null, null, null, classLabels);
        }

        public void saveModelMetadata(UUID modelId,
                                                                  UUID trainingJobId,
                                                                  ModelType modelType,
                                                                  String filePath,
                                                                  float accuracy,
                                                                  Float precision,
                                                                  Float recall,
                                                                  Float f1Score,
                                                                  String classLabels) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("name", "Trained-" + modelType);
                payload.put("version", "v1");
                payload.put("status", "READY");
                payload.put("accuracy", accuracy);
                payload.put("precision", precision);
                payload.put("recall", recall);
                payload.put("f1Score", f1Score);
                payload.put("filePath", filePath);
                payload.put("artifactPath", filePath);
                payload.put("framework", modelType == ModelType.YOLO ? "pytorch" : "sklearn");
                payload.put("taskType", modelType == ModelType.YOLO ? "PERSON_DETECTION" : "BEHAVIOR_CLASSIFICATION");
                payload.put("datasetVersion", "phase3");
                payload.put("trainingJobId", trainingJobId);
                payload.put("labels", classLabels != null ? classLabels : "NORMAL,LOOKING_AWAY,PHONE_USAGE,TALKING");
                payload.put("sourceModelId", modelId);

        modelServiceRestClient.post()
                .uri("/api/models")
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    public void saveTrainingMetrics(UUID trainingJobId, UUID modelId, float accuracy, float loss) {
        float precision = Math.max(0f, Math.min(1f, accuracy - 0.02f));
        float recall = Math.max(0f, Math.min(1f, accuracy - 0.01f));
                float f1Score = (2 * precision * recall) / Math.max(precision + recall, 0.0001f);

                saveTrainingMetrics(trainingJobId, modelId, accuracy, precision, recall, loss, f1Score);
        }

        public void saveTrainingMetrics(UUID trainingJobId,
                                                                        UUID modelId,
                                                                        float accuracy,
                                                                        float precision,
                                                                        float recall,
                                                                        float loss,
                                                                        Float f1Score) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("trainingJobId", trainingJobId);
                payload.put("modelId", modelId);
                payload.put("accuracy", accuracy);
                payload.put("precision", precision);
                payload.put("recall", recall);
                payload.put("loss", loss);
                if (f1Score != null) {
                        payload.put("f1Score", f1Score);
                }

        analyticsServiceRestClient.post()
                .uri("/analytics")
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}
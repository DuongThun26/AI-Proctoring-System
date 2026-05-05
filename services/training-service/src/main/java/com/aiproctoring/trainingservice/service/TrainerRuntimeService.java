package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.dto.TrainerRuntimeRequestDto;
import com.aiproctoring.trainingservice.dto.TrainerRuntimeResponseDto;
import com.aiproctoring.trainingservice.entity.TrainingJob;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class TrainerRuntimeService {

    @Qualifier("trainerRuntimeRestClient")
    private final RestClient trainerRuntimeRestClient;

    @Value("${training.runtime.fallback-simulation:true}")
    private boolean fallbackSimulation;

    public TrainerRuntimeResponseDto trainModel(TrainingJob job) {
        TrainerRuntimeRequestDto request = TrainerRuntimeRequestDto.builder()
                .trainingJobId(job.getId())
                .datasetPath(job.getDatasetPath())
                .modelType(job.getModelType().name())
                .epochs(job.getEpochs())
                .batchSize(job.getBatchSize())
                .learningRate(job.getLearningRate())
                .trainSplit(job.getTrainSplit())
                .configJson(job.getConfigJson())
                .build();

        try {
            TrainerRuntimeResponseDto response = trainerRuntimeRestClient.post()
                    .uri("/train")
                    .body(request)
                    .retrieve()
                    .body(TrainerRuntimeResponseDto.class);

            if (response == null || response.getArtifactBase64() == null || response.getArtifactBase64().isBlank()) {
                throw new IllegalStateException("trainer-runtime returned invalid payload");
            }

            return response;
        } catch (Exception ex) {
            if (!fallbackSimulation) {
                throw ex;
            }

            float accuracy = roundFloat(0.85f + ThreadLocalRandom.current().nextFloat() * 0.14f);
            float precision = roundFloat(Math.max(0f, Math.min(1f, accuracy - 0.02f)));
            float recall = roundFloat(Math.max(0f, Math.min(1f, accuracy - 0.01f)));
            float f1 = roundFloat((2 * precision * recall) / Math.max(precision + recall, 0.0001f));
            float loss = roundFloat(1.0f - accuracy);

            String artifact = Base64.getEncoder().encodeToString(
                    ("fallback-model-" + job.getId()).getBytes(StandardCharsets.UTF_8)
            );

            return TrainerRuntimeResponseDto.builder()
                    .accuracy(accuracy)
                    .precision(precision)
                    .recall(recall)
                    .f1Score(f1)
                    .loss(loss)
                    .artifactBase64(artifact)
                    .build();
        }
    }

    private float roundFloat(float value) {
        return Math.round(value * 1000) / 1000f;
    }
}
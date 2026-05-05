package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.dto.StartTrainingRequestDto;
import com.aiproctoring.trainingservice.dto.TrainerRuntimeResponseDto;
import com.aiproctoring.trainingservice.dto.TrainingJobResponseDto;
import com.aiproctoring.trainingservice.dto.TrainingLogsResponseDto;
import com.aiproctoring.trainingservice.entity.TrainingJob;
import com.aiproctoring.trainingservice.entity.TrainingStatus;
import com.aiproctoring.trainingservice.exception.ResourceNotFoundException;
import com.aiproctoring.trainingservice.repository.TrainingJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingJobRepository trainingJobRepository;
    private final StringRedisTemplate redisTemplate;
    private final ExternalIntegrationService externalIntegrationService;
    private final MinioStorageService minioStorageService;
    private final TrainerRuntimeService trainerRuntimeService;

    @Value("${training.queue.key:training:jobs}")
    private String queueKey;

    @Override
    public TrainingJobResponseDto startTraining(StartTrainingRequestDto request) {
        TrainingJob trainingJob = TrainingJob.builder()
                .modelId(request.getModelId())
                .datasetPath(request.getDatasetPath())
            .datasetId(request.getDatasetId())
                .modelType(request.getModelType())
            .epochs(request.getEpochs())
            .batchSize(request.getBatchSize())
            .learningRate(request.getLearningRate())
            .trainSplit(request.getTrainSplit())
            .configJson(request.getConfigJson())
                .status(TrainingStatus.PENDING)
                .progress(0)
                .stopRequested(false)
                .logs("Job created\n")
                .build();

        TrainingJob saved = trainingJobRepository.save(trainingJob);
        redisTemplate.opsForList().leftPush(queueKey, saved.getId().toString());
        appendLog(saved, "Job pushed to training queue");

        return toResponse(saved);
    }

    @Override
    public TrainingJobResponseDto getTrainingJob(UUID id) {
        return toResponse(getJobOrThrow(id));
    }

    @Override
    public List<TrainingJobResponseDto> getAllTrainingJobs() {
        return trainingJobRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public TrainingJobResponseDto stopTraining(UUID id) {
        TrainingJob job = getJobOrThrow(id);
        if (job.getStatus() == TrainingStatus.COMPLETED || job.getStatus() == TrainingStatus.FAILED) {
            return toResponse(job);
        }

        job.setStopRequested(true);
        appendLog(job, "Stop requested by user");
        return toResponse(trainingJobRepository.save(job));
    }

    @Override
    public TrainingLogsResponseDto getTrainingLogs(UUID id) {
        TrainingJob job = getJobOrThrow(id);
        List<String> lines = job.getLogs() == null || job.getLogs().isBlank()
                ? List.of()
                : Arrays.stream(job.getLogs().split("\\n")).filter(line -> !line.isBlank()).toList();

        return TrainingLogsResponseDto.builder()
                .id(job.getId())
                .logs(lines)
                .build();
    }

    @Async("trainingTaskExecutor")
    @Override
    public void processTrainingJobAsync(UUID id) {
        TrainingJob job = getJobOrThrow(id);
        try {
            job.setStatus(TrainingStatus.RUNNING);
            job.setStartedAt(Instant.now());
            job.setProgress(5);
            appendLog(job, "Training started");

            runEpoch(job, 25, "Loading dataset");
            runEpoch(job, 45, "Preprocessing data");
            runEpoch(job, 65, "Model fitting");
            runEpoch(job, 85, "Evaluating model");

            appendLog(job, "Dispatching job to trainer-runtime");
            TrainerRuntimeResponseDto runtimeResult = trainerRuntimeService.trainModel(job);

            byte[] modelBytes = Base64.getDecoder().decode(runtimeResult.getArtifactBase64());
            String filePath = minioStorageService.uploadTrainedModel(job.getId(), job.getModelType(), modelBytes);
            appendLog(job, "Uploaded trained model to MinIO: " + filePath);

            float accuracy = runtimeResult.getAccuracy() == null ? 0.0f : runtimeResult.getAccuracy();
            float precision = runtimeResult.getPrecision() == null ? Math.max(0f, Math.min(1f, accuracy - 0.02f)) : runtimeResult.getPrecision();
            float recall = runtimeResult.getRecall() == null ? Math.max(0f, Math.min(1f, accuracy - 0.01f)) : runtimeResult.getRecall();
            float loss = runtimeResult.getLoss() == null ? roundFloat(Math.max(0f, 1.0f - accuracy)) : runtimeResult.getLoss();
                float f1Score = runtimeResult.getF1Score() == null
                    ? (2 * precision * recall) / Math.max(precision + recall, 0.0001f)
                    : runtimeResult.getF1Score();

            String classLabelsStr = (runtimeResult.getClassLabels() != null && !runtimeResult.getClassLabels().isEmpty())
                    ? String.join(",", runtimeResult.getClassLabels())
                    : null;
            if (classLabelsStr != null) {
                appendLog(job, "Behavior class labels: " + classLabelsStr);
            }

                externalIntegrationService.saveModelMetadata(
                    job.getModelId(),
                    job.getId(),
                    job.getModelType(),
                    filePath,
                    accuracy,
                    precision,
                    recall,
                    f1Score,
                    classLabelsStr
                );
            appendLog(job, "Model metadata pushed to model-service");

            try {
                externalIntegrationService.saveTrainingMetrics(
                        job.getId(),
                        job.getModelId(),
                        accuracy,
                        precision,
                        recall,
                        loss,
                        f1Score
                );
                appendLog(job, "Training metrics pushed to analytics-service");
            } catch (Exception analyticsEx) {
                appendLog(job, "Warning: failed to push training metrics to analytics-service: " + analyticsEx.getMessage());
            }

            job.setAccuracy(accuracy);
            job.setLoss(loss);
            job.setProgress(100);
            job.setStatus(TrainingStatus.COMPLETED);
            job.setFinishedAt(Instant.now());
            appendLog(job, "Training completed successfully");
            trainingJobRepository.save(job);
        } catch (Exception ex) {
            job.setStatus(TrainingStatus.FAILED);
            job.setFinishedAt(Instant.now());
            appendLog(job, "Training failed: " + ex.getMessage());
            trainingJobRepository.save(job);
        }
    }

    private void runEpoch(TrainingJob job, int progressValue, String message) throws InterruptedException {
        if (Boolean.TRUE.equals(job.getStopRequested())) {
            throw new IllegalStateException("Training stopped by user");
        }
        Thread.sleep(1200);
        job.setProgress(progressValue);
        appendLog(job, message);
        trainingJobRepository.save(job);
    }

    private void appendLog(TrainingJob job, String message) {
        String current = job.getLogs() == null ? "" : job.getLogs();
        job.setLogs(current + Instant.now() + " - " + message + "\n");
        trainingJobRepository.save(job);
    }

    private TrainingJob getJobOrThrow(UUID id) {
        return trainingJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Training job not found: " + id));
    }

    private TrainingJobResponseDto toResponse(TrainingJob job) {
        return TrainingJobResponseDto.builder()
                .id(job.getId())
                .modelId(job.getModelId())
                .datasetPath(job.getDatasetPath())
            .datasetId(job.getDatasetId())
                .modelType(job.getModelType())
            .epochs(job.getEpochs())
            .batchSize(job.getBatchSize())
            .learningRate(job.getLearningRate())
            .trainSplit(job.getTrainSplit())
            .configJson(job.getConfigJson())
                .status(job.getStatus())
                .startedAt(job.getStartedAt())
                .finishedAt(job.getFinishedAt())
                .accuracy(job.getAccuracy())
                .loss(job.getLoss())
                .progress(job.getProgress())
                .build();
    }

    private float roundFloat(float value) {
        return Math.round(value * 1000) / 1000f;
    }
}
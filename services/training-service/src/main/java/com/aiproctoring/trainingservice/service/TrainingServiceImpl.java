package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.dto.StartTrainingRequestDto;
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

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingJobRepository trainingJobRepository;
    private final StringRedisTemplate redisTemplate;
    private final ExternalIntegrationService externalIntegrationService;
    private final MinioStorageService minioStorageService;

    @Value("${training.queue.key:training:jobs}")
    private String queueKey;

    @Override
    public TrainingJobResponseDto startTraining(StartTrainingRequestDto request) {
        TrainingJob trainingJob = TrainingJob.builder()
                .modelId(request.getModelId())
                .datasetPath(request.getDatasetPath())
                .modelType(request.getModelType())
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

            float accuracy = roundFloat(0.85f + ThreadLocalRandom.current().nextFloat() * 0.14f);
            float loss = roundFloat(0.05f + ThreadLocalRandom.current().nextFloat() * 0.4f);

            byte[] modelBytes = ("mock-model-" + job.getId()).getBytes(StandardCharsets.UTF_8);
            String filePath = minioStorageService.uploadTrainedModel(job.getId(), job.getModelType(), modelBytes);
            appendLog(job, "Uploaded trained model to MinIO: " + filePath);

            externalIntegrationService.saveModelMetadata(job.getModelId(), job.getModelType(), filePath, accuracy);
            appendLog(job, "Model metadata pushed to model-service");

            try {
                externalIntegrationService.saveTrainingMetrics(job.getId(), job.getModelId(), accuracy, loss);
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
                .modelType(job.getModelType())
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
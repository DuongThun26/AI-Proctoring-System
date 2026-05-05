package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.dto.StartTrainingRequestDto;
import com.aiproctoring.trainingservice.dto.TrainerRuntimeResponseDto;
import com.aiproctoring.trainingservice.dto.TrainingJobResponseDto;
import com.aiproctoring.trainingservice.entity.ModelType;
import com.aiproctoring.trainingservice.entity.TrainingJob;
import com.aiproctoring.trainingservice.entity.TrainingStatus;
import com.aiproctoring.trainingservice.repository.TrainingJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private TrainingJobRepository trainingJobRepository;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ExternalIntegrationService externalIntegrationService;

    @Mock
    private MinioStorageService minioStorageService;

        @Mock
        private TrainerRuntimeService trainerRuntimeService;

    @InjectMocks
    private TrainingServiceImpl trainingService;

    private UUID jobId;
    private ListOperations<String, String> listOperations;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(trainingService, "queueKey", "training:jobs");
        jobId = UUID.randomUUID();
    }

    @Test
    void shouldStartTrainingAndPushIntoQueue() {
        listOperations = mock(ListOperations.class);
        when(redisTemplate.opsForList()).thenReturn(listOperations);

        StartTrainingRequestDto request = StartTrainingRequestDto.builder()
                .modelId(UUID.randomUUID())
                .datasetPath("datasets/train-1")
                .modelType(ModelType.CNN)
                .build();

        ArgumentCaptor<TrainingJob> captor = ArgumentCaptor.forClass(TrainingJob.class);
        when(trainingJobRepository.save(any(TrainingJob.class))).thenAnswer(invocation -> {
            TrainingJob job = invocation.getArgument(0);
            if (job.getId() == null) {
                job.setId(jobId);
            }
            return job;
        });

        TrainingJobResponseDto response = trainingService.startTraining(request);

        verify(trainingJobRepository, times(2)).save(captor.capture());
        verify(listOperations, times(1)).leftPush("training:jobs", jobId.toString());
        assertEquals(TrainingStatus.PENDING, response.getStatus());
        assertEquals(0, response.getProgress());
    }

    @Test
    void shouldProcessTrainingJobSuccessfully() throws Exception {
        TrainingJob job = TrainingJob.builder()
                .id(jobId)
                .modelId(UUID.randomUUID())
                .datasetPath("datasets/train-2")
                .modelType(ModelType.YOLO)
                .status(TrainingStatus.PENDING)
                .progress(0)
                .stopRequested(false)
                .logs("")
                .build();

        when(trainingJobRepository.findById(jobId)).thenReturn(Optional.of(job));
        when(trainingJobRepository.save(any(TrainingJob.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(trainerRuntimeService.trainModel(any(TrainingJob.class))).thenReturn(
                TrainerRuntimeResponseDto.builder()
                        .accuracy(0.95f)
                        .precision(0.93f)
                        .recall(0.94f)
                        .f1Score(0.935f)
                        .loss(0.05f)
                        .artifactBase64("bW9jay1tb2RlbA==")
                        .build()
        );
        when(minioStorageService.uploadTrainedModel(any(UUID.class), any(ModelType.class), any(byte[].class)))
                .thenReturn("training-models/models/mock.pt");
        doNothing().when(externalIntegrationService)
                .saveModelMetadata(any(UUID.class), any(UUID.class), any(ModelType.class), any(String.class), any(Float.class), any());
        doNothing().when(externalIntegrationService)
                .saveTrainingMetrics(any(UUID.class), any(UUID.class), any(Float.class), any(Float.class), any(Float.class), any(Float.class), any());

        trainingService.processTrainingJobAsync(jobId);

        assertEquals(TrainingStatus.COMPLETED, job.getStatus());
        assertEquals(100, job.getProgress());
        verify(externalIntegrationService, times(1))
                .saveModelMetadata(any(UUID.class), any(UUID.class), any(ModelType.class), any(String.class), any(Float.class), any());
        verify(externalIntegrationService, times(1))
                .saveTrainingMetrics(any(UUID.class), any(UUID.class), any(Float.class), any(Float.class), any(Float.class), any(Float.class), any());
    }

    @Test
    void shouldCompleteTrainingWhenAnalyticsPushFails() throws Exception {
        TrainingJob job = TrainingJob.builder()
                .id(jobId)
                .modelId(UUID.randomUUID())
                .datasetPath("datasets/train-2")
                .modelType(ModelType.YOLO)
                .status(TrainingStatus.PENDING)
                .progress(0)
                .stopRequested(false)
                .logs("")
                .build();

        when(trainingJobRepository.findById(jobId)).thenReturn(Optional.of(job));
        when(trainingJobRepository.save(any(TrainingJob.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(trainerRuntimeService.trainModel(any(TrainingJob.class))).thenReturn(
                TrainerRuntimeResponseDto.builder()
                        .accuracy(0.92f)
                        .precision(0.90f)
                        .recall(0.91f)
                        .f1Score(0.905f)
                        .loss(0.08f)
                        .artifactBase64("bW9jay1tb2RlbA==")
                        .build()
        );
        when(minioStorageService.uploadTrainedModel(any(UUID.class), any(ModelType.class), any(byte[].class)))
                .thenReturn("training-models/models/mock.pt");
        doNothing().when(externalIntegrationService)
                .saveModelMetadata(any(UUID.class), any(UUID.class), any(ModelType.class), any(String.class), any(Float.class), any());
        doThrow(new RuntimeException("analytics down")).when(externalIntegrationService)
                .saveTrainingMetrics(any(UUID.class), any(UUID.class), any(Float.class), any(Float.class), any(Float.class), any(Float.class), any());

        trainingService.processTrainingJobAsync(jobId);

        assertEquals(TrainingStatus.COMPLETED, job.getStatus());
        verify(externalIntegrationService, times(1))
                .saveTrainingMetrics(any(UUID.class), any(UUID.class), any(Float.class), any(Float.class), any(Float.class), any(Float.class), any());
    }
}
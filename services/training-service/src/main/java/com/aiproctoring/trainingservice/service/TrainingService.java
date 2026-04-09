package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.dto.StartTrainingRequestDto;
import com.aiproctoring.trainingservice.dto.TrainingJobResponseDto;
import com.aiproctoring.trainingservice.dto.TrainingLogsResponseDto;

import java.util.List;
import java.util.UUID;

public interface TrainingService {
    TrainingJobResponseDto startTraining(StartTrainingRequestDto request);

    TrainingJobResponseDto getTrainingJob(UUID id);

    List<TrainingJobResponseDto> getAllTrainingJobs();

    TrainingJobResponseDto stopTraining(UUID id);

    TrainingLogsResponseDto getTrainingLogs(UUID id);

    void processTrainingJobAsync(UUID id);
}
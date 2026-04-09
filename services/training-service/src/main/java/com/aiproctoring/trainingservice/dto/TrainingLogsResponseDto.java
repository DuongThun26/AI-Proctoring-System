package com.aiproctoring.trainingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class TrainingLogsResponseDto {
    private final UUID id;
    private final List<String> logs;
}
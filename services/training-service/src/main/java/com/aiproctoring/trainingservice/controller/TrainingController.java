package com.aiproctoring.trainingservice.controller;

import com.aiproctoring.trainingservice.dto.StartTrainingRequestDto;
import com.aiproctoring.trainingservice.dto.TrainingJobResponseDto;
import com.aiproctoring.trainingservice.dto.TrainingLogsResponseDto;
import com.aiproctoring.trainingservice.service.TrainingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/training")
@RequiredArgsConstructor
public class TrainingController {

    private final TrainingService trainingService;

    @PostMapping("/start")
    public ResponseEntity<TrainingJobResponseDto> startTraining(@Valid @RequestBody StartTrainingRequestDto request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(trainingService.startTraining(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingJobResponseDto> getTrainingJob(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.getTrainingJob(id));
    }

    @GetMapping
    public ResponseEntity<List<TrainingJobResponseDto>> getAllTrainingJobs() {
        return ResponseEntity.ok(trainingService.getAllTrainingJobs());
    }

    @PostMapping("/{id}/stop")
    public ResponseEntity<TrainingJobResponseDto> stopTraining(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.stopTraining(id));
    }

    @GetMapping("/{id}/logs")
    public ResponseEntity<TrainingLogsResponseDto> getTrainingLogs(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.getTrainingLogs(id));
    }
}
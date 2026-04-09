package com.aiproctoring.trainingservice.controller;

import com.aiproctoring.trainingservice.dto.StartTrainingRequestDto;
import com.aiproctoring.trainingservice.dto.TrainingJobResponseDto;
import com.aiproctoring.trainingservice.dto.TrainingLogsResponseDto;
import com.aiproctoring.trainingservice.entity.ModelType;
import com.aiproctoring.trainingservice.entity.TrainingStatus;
import com.aiproctoring.trainingservice.service.TrainingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({TrainingController.class, HealthController.class})
class TrainingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TrainingService trainingService;

    @Test
    void shouldReturnHealthStatus() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void shouldStartTraining() throws Exception {
        UUID id = UUID.randomUUID();
        StartTrainingRequestDto request = StartTrainingRequestDto.builder()
                .modelId(UUID.randomUUID())
                .datasetPath("datasets/v1")
                .modelType(ModelType.CNN)
                .build();

        TrainingJobResponseDto response = TrainingJobResponseDto.builder()
                .id(id)
                .modelId(request.getModelId())
                .datasetPath(request.getDatasetPath())
                .modelType(request.getModelType())
                .status(TrainingStatus.PENDING)
                .progress(0)
                .build();

        when(trainingService.startTraining(any(StartTrainingRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/training/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void shouldGetTrainingById() throws Exception {
        UUID id = UUID.randomUUID();
        TrainingJobResponseDto response = TrainingJobResponseDto.builder()
                .id(id)
                .modelId(UUID.randomUUID())
                .datasetPath("datasets/v1")
                .modelType(ModelType.YOLO)
                .status(TrainingStatus.RUNNING)
                .progress(65)
                .build();

        when(trainingService.getTrainingJob(id)).thenReturn(response);

        mockMvc.perform(get("/training/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress").value(65));
    }

    @Test
    void shouldGetTrainingLogs() throws Exception {
        UUID id = UUID.randomUUID();
        when(trainingService.getTrainingLogs(eq(id))).thenReturn(TrainingLogsResponseDto.builder()
                .id(id)
                .logs(List.of("line-1", "line-2"))
                .build());

        mockMvc.perform(get("/training/{id}/logs", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logs[0]").value("line-1"));
    }
}
package com.aiproctoring.modelservice.controller;

import com.aiproctoring.modelservice.dto.ModelRequestDto;
import com.aiproctoring.modelservice.dto.ModelResponseDto;
import com.aiproctoring.modelservice.entity.ModelStatus;
import com.aiproctoring.modelservice.service.ModelService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ModelController.class)
class ModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ModelService modelService;

    @Test
    void shouldReturnHealthStatus() throws Exception {
        mockMvc.perform(get("/api/models/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void shouldGetAllModels() throws Exception {
        ModelResponseDto response = ModelResponseDto.builder()
                .id(UUID.randomUUID())
                .name("ProctorNet")
                .version("v1")
                .status(ModelStatus.READY)
                .accuracy(0.95f)
                .filePath("minio/models/proctornet-v1.bin")
                .createdAt(Instant.now())
                .build();

        when(modelService.getAllModels()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("ProctorNet"));
    }

    @Test
    void shouldCreateModel() throws Exception {
        UUID modelId = UUID.randomUUID();
        ModelRequestDto request = ModelRequestDto.builder()
                .name("ProctorNet")
                .version("v1")
                .status(ModelStatus.TRAINING)
                .accuracy(0.89f)
                .filePath("minio/models/proctornet-v1.bin")
                .build();

        ModelResponseDto response = ModelResponseDto.builder()
                .id(modelId)
                .name(request.getName())
                .version(request.getVersion())
                .status(request.getStatus())
                .accuracy(request.getAccuracy())
                .filePath(request.getFilePath())
                .createdAt(Instant.now())
                .build();

        when(modelService.createModel(any(ModelRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(modelId.toString()));
    }

    @Test
    void shouldUpdateModel() throws Exception {
        UUID modelId = UUID.randomUUID();
        ModelRequestDto request = ModelRequestDto.builder()
                .name("ProctorNet")
                .version("v2")
                .status(ModelStatus.READY)
                .accuracy(0.96f)
                .filePath("minio/models/proctornet-v2.bin")
                .build();

        ModelResponseDto response = ModelResponseDto.builder()
                .id(modelId)
                .name(request.getName())
                .version(request.getVersion())
                .status(request.getStatus())
                .accuracy(request.getAccuracy())
                .filePath(request.getFilePath())
                .createdAt(Instant.now())
                .build();

        when(modelService.updateModel(eq(modelId), any(ModelRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/models/{id}", modelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("v2"));
    }

    @Test
    void shouldDeleteModel() throws Exception {
        UUID modelId = UUID.randomUUID();
        doNothing().when(modelService).deleteModel(modelId);

        mockMvc.perform(delete("/api/models/{id}", modelId))
                .andExpect(status().isNoContent());
    }
}

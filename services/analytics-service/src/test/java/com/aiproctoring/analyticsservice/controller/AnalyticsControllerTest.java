package com.aiproctoring.analyticsservice.controller;

import com.aiproctoring.analyticsservice.dto.AnalyticsSummaryDto;
import com.aiproctoring.analyticsservice.dto.ChartDataDto;
import com.aiproctoring.analyticsservice.dto.MetricsRequestDto;
import com.aiproctoring.analyticsservice.dto.MetricsResponseDto;
import com.aiproctoring.analyticsservice.service.AnalyticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AnalyticsController.class, HealthController.class})
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnalyticsService analyticsService;

    @Test
    void shouldReturnHealthStatus() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void shouldSaveMetrics() throws Exception {
        UUID id = UUID.randomUUID();
        UUID modelId = UUID.randomUUID();

        MetricsRequestDto request = MetricsRequestDto.builder()
                .modelId(modelId)
                .accuracy(0.92f)
                .precision(0.89f)
                .recall(0.91f)
                .loss(0.08f)
                .build();

        MetricsResponseDto response = MetricsResponseDto.builder()
                .id(id)
                .modelId(modelId)
                .accuracy(0.92f)
                .precision(0.89f)
                .recall(0.91f)
                .loss(0.08f)
                .createdAt(Instant.now())
                .build();

        when(analyticsService.saveMetrics(any(MetricsRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/analytics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.accuracy").value(0.92));
    }

    @Test
    void shouldGetAllMetricsPaginated() throws Exception {
        MetricsResponseDto item = MetricsResponseDto.builder()
                .id(UUID.randomUUID())
                .modelId(UUID.randomUUID())
                .accuracy(0.9f)
                .precision(0.88f)
                .recall(0.87f)
                .loss(0.1f)
                .createdAt(Instant.now())
                .build();

        when(analyticsService.getAllMetrics(0, 10, null))
                .thenReturn(new PageImpl<>(List.of(item), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/analytics?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].accuracy").value(0.9));
    }

    @Test
    void shouldGetMetricsByModelId() throws Exception {
        UUID modelId = UUID.randomUUID();
        MetricsResponseDto item = MetricsResponseDto.builder()
                .id(UUID.randomUUID())
                .modelId(modelId)
                .accuracy(0.95f)
                .precision(0.93f)
                .recall(0.90f)
                .loss(0.05f)
                .createdAt(Instant.now())
                .build();

        when(analyticsService.getMetricsByModelId(modelId)).thenReturn(List.of(item));

        mockMvc.perform(get("/analytics/models/{modelId}", modelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accuracy").value(0.95));
    }

    @Test
    void shouldGetSummary() throws Exception {
        UUID bestModel = UUID.randomUUID();
        when(analyticsService.getSummary()).thenReturn(AnalyticsSummaryDto.builder()
                .totalModelsTrained(5L)
                .averageAccuracy(0.88)
                .bestModelId(bestModel)
                .bestModelAccuracy(0.97f)
                .build());

        mockMvc.perform(get("/analytics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalModelsTrained").value(5))
                .andExpect(jsonPath("$.bestModelAccuracy").value(0.97));
    }

    @Test
    void shouldGetTopModels() throws Exception {
        MetricsResponseDto item = MetricsResponseDto.builder()
                .id(UUID.randomUUID())
                .modelId(UUID.randomUUID())
                .accuracy(0.98f)
                .precision(0.97f)
                .recall(0.96f)
                .loss(0.02f)
                .createdAt(Instant.now())
                .build();

        when(analyticsService.getTopModels(anyInt())).thenReturn(List.of(item));

        mockMvc.perform(get("/analytics/top-models?limit=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accuracy").value(0.98));
    }

    @Test
    void shouldGetChartData() throws Exception {
        when(analyticsService.getChartData()).thenReturn(ChartDataDto.builder()
                .labels(List.of("model-1"))
                .accuracyValues(List.of(0.9f))
                .lossValues(List.of(0.1f))
                .precisionValues(List.of(0.88f))
                .recallValues(List.of(0.87f))
                .timestamps(List.of(Instant.now()))
                .build());

        mockMvc.perform(get("/analytics/chart-data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.labels[0]").value("model-1"));
    }

    @Test
    void shouldDeleteMetrics() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(analyticsService).deleteMetrics(id);

        mockMvc.perform(delete("/analytics/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn400WhenModelIdMissing() throws Exception {
        MetricsRequestDto bad = MetricsRequestDto.builder()
                .accuracy(0.9f)
                .precision(0.9f)
                .recall(0.9f)
                .loss(0.1f)
                .build();

        mockMvc.perform(post("/analytics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenAccuracyOutOfRange() throws Exception {
        MetricsRequestDto bad = MetricsRequestDto.builder()
                .modelId(UUID.randomUUID())
                .accuracy(1.5f)
                .precision(0.9f)
                .recall(0.9f)
                .loss(0.1f)
                .build();

        mockMvc.perform(post("/analytics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }
}

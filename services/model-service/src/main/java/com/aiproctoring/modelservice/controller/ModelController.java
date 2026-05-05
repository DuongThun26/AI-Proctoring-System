package com.aiproctoring.modelservice.controller;

import com.aiproctoring.modelservice.dto.ModelRequestDto;
import com.aiproctoring.modelservice.dto.ModelResponseDto;
import com.aiproctoring.modelservice.service.ModelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
public class ModelController {

    private final ModelService modelService;

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @GetMapping
    public ResponseEntity<List<ModelResponseDto>> getAllModels() {
        return ResponseEntity.ok(modelService.getAllModels());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModelResponseDto> getModelById(@PathVariable UUID id) {
        return ResponseEntity.ok(modelService.getModelById(id));
    }

    @PostMapping
    public ResponseEntity<ModelResponseDto> createModel(@Valid @RequestBody ModelRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(modelService.createModel(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ModelResponseDto> updateModel(@PathVariable UUID id,
                                                        @Valid @RequestBody ModelRequestDto request) {
        return ResponseEntity.ok(modelService.updateModel(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModel(@PathVariable UUID id) {
        modelService.deleteModel(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/analytics/by-type")
    public ResponseEntity<Map<String, Object>> getAnalyticsByType() {
        return ResponseEntity.ok(modelService.getAnalyticsByType());
    }

    @GetMapping("/analytics/comparison")
    public ResponseEntity<List<ModelResponseDto>> getModelComparison() {
        return ResponseEntity.ok(modelService.getAllModels());
    }

    @GetMapping("/analytics/performance")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics() {
        return ResponseEntity.ok(modelService.getPerformanceMetrics());
    }
}

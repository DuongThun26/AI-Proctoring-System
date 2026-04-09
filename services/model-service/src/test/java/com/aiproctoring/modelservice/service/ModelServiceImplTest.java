package com.aiproctoring.modelservice.service;

import com.aiproctoring.modelservice.dto.ModelRequestDto;
import com.aiproctoring.modelservice.dto.ModelResponseDto;
import com.aiproctoring.modelservice.entity.ModelEntity;
import com.aiproctoring.modelservice.entity.ModelStatus;
import com.aiproctoring.modelservice.exception.ResourceNotFoundException;
import com.aiproctoring.modelservice.repository.ModelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModelServiceImplTest {

    @Mock
    private ModelRepository modelRepository;

    @InjectMocks
    private ModelServiceImpl modelService;

    private UUID modelId;
    private ModelEntity modelEntity;
    private ModelRequestDto requestDto;

    @BeforeEach
    void setUp() {
        modelId = UUID.randomUUID();
        modelEntity = ModelEntity.builder()
                .id(modelId)
                .name("ProctorNet")
                .version("v1")
                .status(ModelStatus.READY)
                .accuracy(0.95f)
                .filePath("minio/models/proctornet-v1.bin")
                .createdAt(Instant.now())
                .build();

        requestDto = ModelRequestDto.builder()
                .name("ProctorNet")
                .version("v1")
                .status(ModelStatus.READY)
                .accuracy(0.95f)
                .filePath("minio/models/proctornet-v1.bin")
                .build();
    }

    @Test
    void shouldGetAllModels() {
        when(modelRepository.findAll()).thenReturn(List.of(modelEntity));

        List<ModelResponseDto> result = modelService.getAllModels();

        assertEquals(1, result.size());
        assertEquals("ProctorNet", result.get(0).getName());
    }

    @Test
    void shouldGetModelById() {
        when(modelRepository.findById(modelId)).thenReturn(Optional.of(modelEntity));

        ModelResponseDto result = modelService.getModelById(modelId);

        assertEquals(modelId, result.getId());
        assertEquals(ModelStatus.READY, result.getStatus());
    }

    @Test
    void shouldThrowWhenModelNotFound() {
        when(modelRepository.findById(modelId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> modelService.getModelById(modelId));
    }

    @Test
    void shouldCreateModel() {
        when(modelRepository.save(any(ModelEntity.class))).thenReturn(modelEntity);

        ModelResponseDto created = modelService.createModel(requestDto);

        assertEquals("ProctorNet", created.getName());
        verify(modelRepository, times(1)).save(any(ModelEntity.class));
    }

    @Test
    void shouldDeleteModel() {
        when(modelRepository.findById(modelId)).thenReturn(Optional.of(modelEntity));

        modelService.deleteModel(modelId);

        verify(modelRepository, times(1)).delete(modelEntity);
    }
}

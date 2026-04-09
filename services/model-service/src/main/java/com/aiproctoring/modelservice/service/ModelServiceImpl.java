package com.aiproctoring.modelservice.service;

import com.aiproctoring.modelservice.dto.ModelRequestDto;
import com.aiproctoring.modelservice.dto.ModelResponseDto;
import com.aiproctoring.modelservice.entity.ModelEntity;
import com.aiproctoring.modelservice.exception.ResourceNotFoundException;
import com.aiproctoring.modelservice.repository.ModelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModelServiceImpl implements ModelService {

    private final ModelRepository modelRepository;

    @Override
    public List<ModelResponseDto> getAllModels() {
        return modelRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ModelResponseDto getModelById(UUID id) {
        ModelEntity model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));
        return toResponse(model);
    }

    @Override
    public ModelResponseDto createModel(ModelRequestDto request) {
        ModelEntity model = ModelEntity.builder()
                .name(request.getName())
                .version(request.getVersion())
                .status(request.getStatus())
                .accuracy(request.getAccuracy())
                .filePath(request.getFilePath())
                .build();

        return toResponse(modelRepository.save(model));
    }

    @Override
    public ModelResponseDto updateModel(UUID id, ModelRequestDto request) {
        ModelEntity model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));

        model.setName(request.getName());
        model.setVersion(request.getVersion());
        model.setStatus(request.getStatus());
        model.setAccuracy(request.getAccuracy());
        model.setFilePath(request.getFilePath());

        return toResponse(modelRepository.save(model));
    }

    @Override
    public void deleteModel(UUID id) {
        ModelEntity model = modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));
        modelRepository.delete(model);
    }

    private ModelResponseDto toResponse(ModelEntity model) {
        return ModelResponseDto.builder()
                .id(model.getId())
                .name(model.getName())
                .version(model.getVersion())
                .status(model.getStatus())
                .accuracy(model.getAccuracy())
                .filePath(model.getFilePath())
                .createdAt(model.getCreatedAt())
                .build();
    }
}

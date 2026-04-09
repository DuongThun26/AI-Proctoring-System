package com.aiproctoring.modelservice.dto;

import com.aiproctoring.modelservice.entity.ModelStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelResponseDto {

    private UUID id;
    private String name;
    private String version;
    private ModelStatus status;
    private Float accuracy;
    private String filePath;
    private Instant createdAt;
}

package com.aiproctoring.modelservice.dto;

import com.aiproctoring.modelservice.entity.ModelStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelRequestDto {

    @NotBlank(message = "name must not be blank")
    private String name;

    @NotBlank(message = "version must not be blank")
    private String version;

    @NotNull(message = "status is required")
    private ModelStatus status;

    @NotNull(message = "accuracy is required")
    private Float accuracy;

    @NotBlank(message = "filePath must not be blank")
    private String filePath;
}

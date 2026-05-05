package com.aiproctoring.trainingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainerRuntimeResponseDto {
    private Float accuracy;
    private Float precision;
    private Float recall;
    private Float f1Score;
    private Float loss;
    private String artifactBase64;
    /** Nhãn các lớp hành vi (e.g. ["NORMAL","LOOKING_AWAY","PHONE_USAGE","TALKING"]) */
    private List<String> classLabels;
}
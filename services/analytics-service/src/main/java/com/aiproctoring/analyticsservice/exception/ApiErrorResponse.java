package com.aiproctoring.analyticsservice.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class ApiErrorResponse {
    private final int status;
    private final String error;
    private final String message;
    private final Instant timestamp;
}

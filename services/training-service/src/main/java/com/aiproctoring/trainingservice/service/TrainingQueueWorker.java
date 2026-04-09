package com.aiproctoring.trainingservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TrainingQueueWorker {

    private final StringRedisTemplate redisTemplate;
    private final TrainingService trainingService;

    @Value("${training.queue.key:training:jobs}")
    private String queueKey;

    @Scheduled(fixedDelayString = "${training.queue.poll-interval-ms:2000}")
    public void consumeQueue() {
        String jobId = redisTemplate.opsForList().rightPop(queueKey);
        if (jobId == null || jobId.isBlank()) {
            return;
        }

        trainingService.processTrainingJobAsync(UUID.fromString(jobId));
    }
}
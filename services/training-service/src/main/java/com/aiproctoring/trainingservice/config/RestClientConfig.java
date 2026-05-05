package com.aiproctoring.trainingservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient modelServiceRestClient(@Value("${external.model-service.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient analyticsServiceRestClient(@Value("${external.analytics-service.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient trainerRuntimeRestClient(@Value("${external.trainer-runtime.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
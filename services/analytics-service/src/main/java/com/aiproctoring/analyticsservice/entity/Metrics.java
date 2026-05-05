package com.aiproctoring.analyticsservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "metrics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Metrics {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID modelId;

    @Column(nullable = false)
    private Float accuracy;

    @Column(nullable = false)
    private Float precision;

    @Column(nullable = false)
    private Float recall;

    @Column(nullable = false)
    private Float loss;

    private Float f1Score;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void beforeSave() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}

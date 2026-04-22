package com.coursework.riskmanagement.domain.model;

import com.coursework.riskmanagement.domain.valueobject.MonteCarloParameters;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Simulation {
    private Long id;
    private String name;
    private SimulationType type;
    private MonteCarloParameters parameters;
    private Portfolio portfolio;
    private SimulationStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private SimulationResult result;

    public enum SimulationType {
        MONTE_CARLO, HISTORICAL, PARAMETRIC
    }

    public enum SimulationStatus {
        PENDING, RUNNING, COMPLETED, FAILED
    }
}

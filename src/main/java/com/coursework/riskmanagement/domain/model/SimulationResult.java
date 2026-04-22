package com.coursework.riskmanagement.domain.model;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimulationResult {
    private Long id;
    private Simulation simulation;
    private Double var95;
    private Double var99;
    private Double cvar95;
    private Double cvar99;
    private Double expectedReturn;
    private Double standardDeviation;
    private Double sharpeRatio;
    private Double maxDrawdown;
    private Map<String, Object> resultData;
}

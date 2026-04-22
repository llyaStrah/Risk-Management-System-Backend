package com.coursework.riskmanagement.domain.valueobject;

public record MonteCarloParameters(
        Integer iterations,
        Integer timeHorizon,
        Double confidenceLevel,
        String distributionType
) {
    public MonteCarloParameters {
        if (iterations == null || iterations <= 0) {
            throw new IllegalArgumentException("Iterations must be positive");
        }
        if (timeHorizon == null || timeHorizon <= 0) {
            throw new IllegalArgumentException("Time horizon must be positive");
        }
        if (confidenceLevel == null || confidenceLevel <= 0 || confidenceLevel >= 1) {
            throw new IllegalArgumentException("Confidence level must be between 0 and 1");
        }
    }
}

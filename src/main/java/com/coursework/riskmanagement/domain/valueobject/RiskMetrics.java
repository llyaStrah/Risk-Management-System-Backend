package com.coursework.riskmanagement.domain.valueobject;

public record RiskMetrics(
        Double valueAtRisk,
        Double conditionalValueAtRisk,
        Double expectedLoss,
        Double standardDeviation,
        Double beta,
        Double sharpeRatio
) {}

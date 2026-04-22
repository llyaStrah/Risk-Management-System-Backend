package com.coursework.riskmanagement.domain.valueobject;

public record ProbabilityDistribution(
        String type,
        Double mean,
        Double standardDeviation,
        Double skewness,
        Double kurtosis
) {}

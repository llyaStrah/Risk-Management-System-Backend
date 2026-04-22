package com.coursework.riskmanagement.domain.valueobject;

public record ConfidenceInterval(
        Double lowerBound,
        Double upperBound,
        Double confidenceLevel
) {}

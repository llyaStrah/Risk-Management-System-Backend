package com.coursework.riskmanagement.application.dto.request;

import jakarta.validation.constraints.*;

public record SimulationRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,
        
        @NotBlank(message = "Type is required")
        String type,
        
        @NotNull(message = "Portfolio ID is required")
        Long portfolioId,
        
        @Min(value = 1000, message = "Iterations must be at least 1000")
        @Max(value = 1000000, message = "Iterations must not exceed 1000000")
        Integer iterations,
        
        @Min(value = 1, message = "Time horizon must be at least 1")
        @Max(value = 365, message = "Time horizon must not exceed 365")
        Integer timeHorizon,
        
        @DecimalMin(value = "0.0", message = "Confidence level must be between 0 and 1")
        @DecimalMax(value = "1.0", message = "Confidence level must be between 0 and 1")
        Double confidenceLevel,
        
        String distributionType
) {}

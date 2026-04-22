package com.coursework.riskmanagement.application.dto.request;

import jakarta.validation.constraints.*;

public record CreateRiskRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,
        
        String description,
        
        @NotBlank(message = "Type is required")
        String type,
        
        @NotBlank(message = "Level is required")
        String level,
        
        @DecimalMin(value = "0.0", message = "Probability must be between 0 and 1")
        @DecimalMax(value = "1.0", message = "Probability must be between 0 and 1")
        Double probability,
        
        @Positive(message = "Impact must be positive")
        Double impact,
        
        @NotNull(message = "Portfolio ID is required")
        Long portfolioId
) {}

package com.coursework.riskmanagement.application.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateRiskRequest(
        @Size(max = 100)
        String name,
        
        String description,
        
        String type,
        
        String level,
        
        @DecimalMin(value = "0.0")
        @DecimalMax(value = "1.0")
        Double probability,
        
        @Positive
        Double impact
) {}

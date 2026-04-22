package com.coursework.riskmanagement.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreatePortfolioRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,
        
        @PositiveOrZero(message = "Total value must be positive or zero")
        Double totalValue
) {}

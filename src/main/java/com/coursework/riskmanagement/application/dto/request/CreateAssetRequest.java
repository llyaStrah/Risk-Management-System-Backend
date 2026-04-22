package com.coursework.riskmanagement.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateAssetRequest(
		@NotBlank(message = "Ticker is required")
		String ticker,
		
		@NotBlank(message = "Name is required")
		String name,
		
		@NotBlank(message = "Type is required")
		String type,
		
		@NotNull(message = "Quantity is required")
		@Positive(message = "Quantity must be positive")
		Double quantity,
		
		@NotNull(message = "Current price is required")
		@Positive(message = "Current price must be positive")
		Double currentPrice,
		
		@NotNull(message = "Portfolio ID is required")
		Long portfolioId
) {}

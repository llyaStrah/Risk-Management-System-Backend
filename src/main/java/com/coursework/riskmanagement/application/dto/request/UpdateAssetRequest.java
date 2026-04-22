package com.coursework.riskmanagement.application.dto.request;

import jakarta.validation.constraints.Positive;

public record UpdateAssetRequest(
		String ticker,
		String name,
		String type,
		
		@Positive(message = "Quantity must be positive")
		Double quantity,
		
		@Positive(message = "Current price must be positive")
		Double currentPrice
) {}

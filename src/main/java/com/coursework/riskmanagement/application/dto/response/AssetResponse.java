package com.coursework.riskmanagement.application.dto.response;

import java.time.LocalDateTime;

public record AssetResponse(
		Long id,
		String ticker,
		String name,
		String type,
		Double quantity,
		Double currentPrice,
		Long portfolioId,
		LocalDateTime createdAt
) {}

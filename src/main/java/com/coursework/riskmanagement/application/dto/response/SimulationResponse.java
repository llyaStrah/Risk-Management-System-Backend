package com.coursework.riskmanagement.application.dto.response;

import java.time.LocalDateTime;

public record SimulationResponse(
        Long id,
        String name,
        String type,
        Long portfolioId,
        String status,
        Integer iterations,
        Integer timeHorizon,
        Double confidenceLevel,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        LocalDateTime createdAt,
        SimulationResultResponse result
) {}

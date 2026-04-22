package com.coursework.riskmanagement.application.dto.response;

import java.time.LocalDateTime;

public record RiskResponse(
        Long id,
        String name,
        String description,
        String type,
        String level,
        Double probability,
        Double impact,
        Long portfolioId,
        LocalDateTime identifiedAt
) {}

package com.coursework.riskmanagement.application.dto.response;

import java.util.Map;

public record SimulationResultResponse(
        Long id,
        Double var95,
        Double var99,
        Double cvar95,
        Double cvar99,
        Double expectedReturn,
        Double standardDeviation,
        Double sharpeRatio,
        Double maxDrawdown,
        Map<String, Object> resultData
) {}

package com.coursework.riskmanagement.application.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record PortfolioResponse(
        Long id,
        String name,
        Long ownerId,
        String ownerUsername,
        Double totalValue,
        Integer assetCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

package com.coursework.riskmanagement.presentation.mapper;

import com.coursework.riskmanagement.application.dto.response.RiskResponse;
import com.coursework.riskmanagement.domain.model.Risk;
import org.springframework.stereotype.Component;

@Component
public class RiskMapper {

    public RiskResponse toResponse(Risk risk) {
        if (risk == null) return null;
        
        return new RiskResponse(
                risk.getId(),
                risk.getName(),
                risk.getDescription(),
                risk.getType() != null ? risk.getType().name() : null,
                risk.getLevel() != null ? risk.getLevel().name() : null,
                risk.getProbability(),
                risk.getImpact(),
                risk.getPortfolio() != null ? risk.getPortfolio().getId() : null,
                risk.getIdentifiedAt()
        );
    }
}

package com.coursework.riskmanagement.presentation.mapper;

import com.coursework.riskmanagement.application.dto.response.PortfolioResponse;
import com.coursework.riskmanagement.domain.model.Portfolio;
import org.springframework.stereotype.Component;

@Component
public class PortfolioMapper {

    public PortfolioResponse toResponse(Portfolio portfolio) {
        if (portfolio == null) return null;
        
        return new PortfolioResponse(
                portfolio.getId(),
                portfolio.getName(),
                portfolio.getOwner() != null ? portfolio.getOwner().getId() : null,
                portfolio.getOwner() != null ? portfolio.getOwner().getUsername() : null,
                portfolio.getTotalValue(),
                portfolio.getAssets() != null ? portfolio.getAssets().size() : 0,
                portfolio.getCreatedAt(),
                portfolio.getUpdatedAt()
        );
    }
}

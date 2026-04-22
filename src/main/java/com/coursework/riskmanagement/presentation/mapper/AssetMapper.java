package com.coursework.riskmanagement.presentation.mapper;

import com.coursework.riskmanagement.application.dto.response.AssetResponse;
import com.coursework.riskmanagement.domain.model.Asset;
import org.springframework.stereotype.Component;

@Component
public class AssetMapper {

	public AssetResponse toResponse(Asset asset) {
		if (asset == null) return null;
		
		return new AssetResponse(
				asset.getId(),
				asset.getTicker(),
				asset.getName(),
				asset.getType() != null ? asset.getType().name() : null,
				asset.getQuantity(),
				asset.getCurrentPrice(),
				asset.getPortfolio() != null ? asset.getPortfolio().getId() : null,
				asset.getCreatedAt()
		);
	}
}

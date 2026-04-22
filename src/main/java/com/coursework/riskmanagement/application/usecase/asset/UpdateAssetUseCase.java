package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.application.dto.request.UpdateAssetRequest;
import com.coursework.riskmanagement.domain.exception.AssetNotFoundException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateAssetUseCase {
	private final AssetRepository assetRepository;

	@Transactional
	public Asset execute(Long id, UpdateAssetRequest request) {
		Asset asset = assetRepository.findById(id)
				.orElseThrow(() -> new AssetNotFoundException("Asset not found with id: " + id));

		if (request.ticker() != null) asset.setTicker(request.ticker());
		if (request.name() != null) asset.setName(request.name());
		if (request.type() != null) asset.setType(Asset.AssetType.valueOf(request.type()));
		if (request.quantity() != null) asset.setQuantity(request.quantity());
		if (request.currentPrice() != null) asset.setCurrentPrice(request.currentPrice());

		return assetRepository.save(asset);
	}
}

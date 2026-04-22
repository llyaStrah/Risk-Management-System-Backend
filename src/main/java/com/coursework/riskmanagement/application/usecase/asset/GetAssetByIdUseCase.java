package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.domain.exception.AssetNotFoundException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAssetByIdUseCase {
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public Asset execute(Long id) {
		return assetRepository.findById(id)
				.orElseThrow(() -> new AssetNotFoundException("Asset not found with id: " + id));
	}
}

package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.domain.exception.AssetNotFoundException;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteAssetUseCase {
	private final AssetRepository assetRepository;

	@Transactional
	public void execute(Long id) {
		if (!assetRepository.existsById(id)) {
			throw new AssetNotFoundException("Asset not found with id: " + id);
		}
		assetRepository.deleteById(id);
	}
}

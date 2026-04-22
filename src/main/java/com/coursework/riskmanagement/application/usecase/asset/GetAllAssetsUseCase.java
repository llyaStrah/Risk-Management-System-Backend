package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAllAssetsUseCase {
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public Page<Asset> execute(Pageable pageable) {
		return assetRepository.findAll(pageable);
	}
}

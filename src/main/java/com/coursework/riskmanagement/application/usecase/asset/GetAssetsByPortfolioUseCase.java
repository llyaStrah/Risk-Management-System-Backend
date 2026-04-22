package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetAssetsByPortfolioUseCase {
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public List<Asset> execute(Long portfolioId) {
		return assetRepository.findByPortfolioId(portfolioId);
	}
}

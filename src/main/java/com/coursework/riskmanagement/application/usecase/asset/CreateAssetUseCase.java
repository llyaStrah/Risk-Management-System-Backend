package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.application.dto.request.CreateAssetRequest;
import com.coursework.riskmanagement.domain.exception.PortfolioNotFoundException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CreateAssetUseCase {
	private final AssetRepository assetRepository;
	private final PortfolioRepository portfolioRepository;

	@Transactional
	public Asset execute(CreateAssetRequest request) {
		Portfolio portfolio = portfolioRepository.findById(request.portfolioId())
				.orElseThrow(() -> new PortfolioNotFoundException("Portfolio not found"));

		Asset asset = Asset.builder()
				.ticker(request.ticker())
				.name(request.name())
				.type(Asset.AssetType.valueOf(request.type()))
				.quantity(request.quantity())
				.currentPrice(request.currentPrice())
				.portfolio(portfolio)
				.createdAt(LocalDateTime.now())
				.build();

		return assetRepository.save(asset);
	}
}

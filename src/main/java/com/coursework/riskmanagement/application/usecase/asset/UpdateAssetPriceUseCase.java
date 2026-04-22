package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.application.util.OwnershipValidator;
import com.coursework.riskmanagement.domain.exception.AssetNotFoundException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import com.coursework.riskmanagement.infrastructure.external.MarketDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateAssetPriceUseCase {
	private final AssetRepository assetRepository;
	private final UserRepository userRepository;
	private final MarketDataService marketDataService;

	@Transactional
	public Asset execute(Long assetId) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));

		Asset asset = assetRepository.findById(assetId)
				.orElseThrow(() -> new AssetNotFoundException("Asset not found"));

		OwnershipValidator.validateAssetOwnership(asset, user);

		try {
			Double newPrice = marketDataService.fetchAssetPrice(asset);
			asset.setCurrentPrice(newPrice);
			log.info("Updated price for {} from {} to {}", asset.getTicker(), asset.getCurrentPrice(), newPrice);
		} catch (Exception e) {
			log.error("Failed to update price for {}: {}", asset.getTicker(), e.getMessage());
			throw new RuntimeException("Failed to fetch price from market data provider");
		}

		return assetRepository.save(asset);
	}
}

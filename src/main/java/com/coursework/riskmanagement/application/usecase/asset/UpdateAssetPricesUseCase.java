package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.application.port.ExternalMarketDataPort;
import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateAssetPricesUseCase {
	
	private final PortfolioRepository portfolioRepository;
	private final AssetRepository assetRepository;
	private final ExternalMarketDataPort marketDataPort;
	
	@Transactional
	public List<Asset> execute(Long portfolioId) {
		log.info("Updating asset prices for portfolio: {}", portfolioId);
		
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found with id: " + portfolioId));
		
		List<Asset> updatedAssets = new ArrayList<>();
		List<Asset> assets = assetRepository.findByPortfolioId(portfolioId);
		
		if (assets.isEmpty()) {
			log.warn("No assets found in portfolio {}", portfolioId);
			return updatedAssets;
		}
		
		// Check if external API is available
		if (!marketDataPort.isAvailable()) {
			log.warn("External market data API is not available, skipping price update");
			throw new RuntimeException("Market data service is currently unavailable");
		}
		
		int successCount = 0;
		int failCount = 0;
		
		for (Asset asset : assets) {
			try {
				Double newPrice = marketDataPort.getCurrentPrice(asset.getTicker());
				
				if (newPrice != null && newPrice > 0) {
					asset.setCurrentPrice(newPrice);
					Asset saved = assetRepository.save(asset);
					updatedAssets.add(saved);
					successCount++;
					log.info("Updated price for {} ({}): {}", asset.getName(), asset.getTicker(), newPrice);
				} else {
					log.warn("Could not fetch price for {} ({})", asset.getName(), asset.getTicker());
					failCount++;
				}
				
				// Add delay to avoid rate limiting (Alpha Vantage free tier: 5 calls/min)
				Thread.sleep(12000); // 12 seconds between calls
				
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				log.error("Price update interrupted for asset {}", asset.getTicker());
				break;
			} catch (Exception e) {
				log.error("Error updating price for asset {}: {}", asset.getTicker(), e.getMessage());
				failCount++;
			}
		}
		
		// Update portfolio total value
		double totalValue = updatedAssets.stream()
				.mapToDouble(asset -> asset.getCurrentPrice() * asset.getQuantity())
				.sum();
		portfolio.setTotalValue(totalValue);
		portfolioRepository.save(portfolio);
		
		log.info("Price update completed for portfolio {}: {} successful, {} failed", 
				portfolioId, successCount, failCount);
		
		return updatedAssets;
	}
}

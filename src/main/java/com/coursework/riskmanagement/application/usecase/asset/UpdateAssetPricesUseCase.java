package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.application.port.ExternalMarketDataPort;
import com.coursework.riskmanagement.application.util.OwnershipValidator;
import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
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
	private final UserRepository userRepository;
	private final ExternalMarketDataPort marketDataPort;
	
	@Transactional
	public List<Asset> execute(Long portfolioId) {
		log.info("Updating asset prices for portfolio: {}", portfolioId);
		
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found with id: " + portfolioId));
		
		// ANALYST and ADMIN can update any portfolio, USER can only update their own
		boolean isAnalystOrAdmin = user.getRoles().stream()
				.anyMatch(role -> role.getName().equals("ROLE_ANALYST") || role.getName().equals("ROLE_ADMIN"));
		
		if (!isAnalystOrAdmin) {
			OwnershipValidator.validatePortfolioOwnership(portfolio, user);
		}
		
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
		boolean rateLimitReached = false;
		
		for (Asset asset : assets) {
			if (rateLimitReached) {
				log.warn("Rate limit reached, using mock prices for remaining assets");
				break;
			}
			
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
				
				if (successCount + failCount < assets.size()) {
					Thread.sleep(12000);
				}
				
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				log.error("Price update interrupted for asset {}", asset.getTicker());
				break;
			} catch (Exception e) {
				log.error("Error updating price for asset {}: {}", asset.getTicker(), e.getMessage());
				if (e.getMessage() != null && e.getMessage().contains("rate limit")) {
					rateLimitReached = true;
				}
				failCount++;
			}
		}
		
		// Update portfolio total value from ALL assets (not just updated ones)
		List<Asset> allAssets = assetRepository.findByPortfolioId(portfolioId);
		double totalValue = allAssets.stream()
				.mapToDouble(asset -> (asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0) * 
						(asset.getQuantity() != null ? asset.getQuantity() : 0.0))
				.sum();
		portfolio.setTotalValue(totalValue);
		portfolioRepository.save(portfolio);
		
		log.info("Price update completed for portfolio {}: {} successful, {} failed, total value: {}", 
				portfolioId, successCount, failCount, totalValue);
		
		return updatedAssets;
	}
}

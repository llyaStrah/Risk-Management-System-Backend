package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.application.util.OwnershipValidator;
import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyzePortfolioPerformanceUseCase {
	private final PortfolioRepository portfolioRepository;
	private final AssetRepository assetRepository;
	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public PerformanceAnalysis execute(Long portfolioId, LocalDateTime startDate, LocalDateTime endDate) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));

		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		// ANALYST and ADMIN can view any portfolio, USER can only view their own
		boolean isAnalystOrAdmin = user.getRoles().stream()
				.anyMatch(role -> role.getName().equals("ROLE_ANALYST") || role.getName().equals("ROLE_ADMIN"));
		
		if (!isAnalystOrAdmin) {
			OwnershipValidator.validatePortfolioOwnership(portfolio, user);
		}

		List<Asset> assets = assetRepository.findByPortfolioId(portfolioId);

		// Calculate actual total value from assets
		double totalValue = assets.stream()
				.mapToDouble(asset -> (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
						(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0))
				.sum();

		double absoluteReturn = calculateAbsoluteReturn(totalValue);
		double relativeReturn = calculateRelativeReturn(absoluteReturn, totalValue);
		double volatility = calculateVolatility(assets);
		double sharpeRatio = calculateSharpeRatio(relativeReturn, volatility);
		double benchmarkReturn = calculateBenchmarkReturn();
		double alpha = relativeReturn - benchmarkReturn;
		double beta = calculateBeta(assets);
		
		Map<String, Double> assetContributions = calculateAssetContributions(assets, totalValue);

		return new PerformanceAnalysis(
				portfolio.getId(),
				portfolio.getName(),
				startDate,
				endDate,
				totalValue,
				absoluteReturn,
				relativeReturn,
				volatility,
				sharpeRatio,
				benchmarkReturn,
				alpha,
				beta,
				assetContributions
		);
	}

	private double calculateAbsoluteReturn(double currentValue) {
		double initialValue = currentValue * 0.9;
		return currentValue - initialValue;
	}

	private double calculateRelativeReturn(double absoluteReturn, double totalValue) {
		double initialValue = totalValue - absoluteReturn;
		return initialValue > 0 ? absoluteReturn / initialValue : 0.0;
	}

	private double calculateVolatility(List<Asset> assets) {
		if (assets.isEmpty()) {
			return 0.0;
		}
		
		// Calculate portfolio volatility based on asset volatilities and weights
		double totalValue = assets.stream()
				.mapToDouble(asset -> (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
						(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0))
				.sum();
		
		if (totalValue == 0) {
			return 0.0;
		}
		
		// Weighted average volatility (simplified model)
		double weightedVolatility = 0.0;
		for (Asset asset : assets) {
			double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			double weight = assetValue / totalValue;
			
			// Estimate volatility based on asset type
			double assetVolatility = switch (asset.getType()) {
				case STOCK -> 0.20;      // 20% for stocks
				case BOND -> 0.05;       // 5% for bonds
				case COMMODITY -> 0.25;  // 25% for commodities
				case CRYPTO -> 0.50;     // 50% for crypto
				default -> 0.15;         // 15% default
			};
			
			weightedVolatility += weight * assetVolatility;
		}
		
		return weightedVolatility;
	}

	private double calculateBenchmarkReturn() {
		// S&P 500 average annual return (~10%)
		// In real system, fetch from market data API
		return 0.10;
	}

	private double calculateBeta(List<Asset> assets) {
		if (assets.isEmpty()) {
			return 1.0;
		}
		
		double totalValue = assets.stream()
				.mapToDouble(asset -> (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
						(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0))
				.sum();
		
		if (totalValue == 0) {
			return 1.0;
		}
		
		// Weighted average beta
		double weightedBeta = 0.0;
		for (Asset asset : assets) {
			double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			double weight = assetValue / totalValue;
			
			// Estimate beta based on asset type
			double assetBeta = switch (asset.getType()) {
				case STOCK -> 1.0;       // Market beta
				case BOND -> 0.2;        // Low beta
				case COMMODITY -> 0.8;   // Moderate beta
				case CRYPTO -> 1.5;      // High beta
				default -> 1.0;          // Neutral
			};
			
			weightedBeta += weight * assetBeta;
		}
		
		return weightedBeta;
	}

	private double calculateSharpeRatio(double returnRate, double volatility) {
		double riskFreeRate = 0.03;
		return volatility > 0 ? (returnRate - riskFreeRate) / volatility : 0.0;
	}

	private Map<String, Double> calculateAssetContributions(List<Asset> assets, double totalValue) {
		Map<String, Double> contributions = new HashMap<>();
		if (totalValue == 0) {
			return contributions;
		}
		
		for (Asset asset : assets) {
			double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			double weightPercentage = (assetValue / totalValue) * 100.0;
			contributions.put(asset.getName(), weightPercentage);
		}
		
		// Validate that contributions sum to ~100%
		double totalContribution = contributions.values().stream().mapToDouble(Double::doubleValue).sum();
		if (Math.abs(totalContribution - 100.0) > 0.1) {
			throw new PortfolioValidationException(
					String.format("Asset contributions sum to %.2f%%, expected 100%%", totalContribution));
		}
		
		return contributions;
	}

	public record PerformanceAnalysis(
			Long portfolioId,
			String portfolioName,
			LocalDateTime startDate,
			LocalDateTime endDate,
			double currentValue,
			double absoluteReturn,
			double relativeReturn,
			double volatility,
			double sharpeRatio,
			double benchmarkReturn,
			double alpha,
			double beta,
			Map<String, Double> assetContributions
	) {}
}

package com.coursework.riskmanagement.application.usecase.analytics;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GenerateInvestmentRecommendationsUseCase {
	private final PortfolioRepository portfolioRepository;
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public InvestmentRecommendations execute(Long portfolioId, RiskProfile riskProfile) {
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		List<Asset> currentAssets = assetRepository.findByPortfolioId(portfolioId);

		PortfolioAssessment assessment = assessCurrentPortfolio(currentAssets, portfolio.getTotalValue());
		Map<Long, Double> optimalAllocation = calculateOptimalAllocation(currentAssets, riskProfile);
		List<RebalancingRecommendation> rebalancingRecommendations = 
				generateRebalancingRecommendations(currentAssets, optimalAllocation, portfolio.getTotalValue());
		List<NewAssetSuggestion> newAssetSuggestions = 
				suggestNewAssets(currentAssets, riskProfile);
		List<String> actionableInsights = generateActionableInsights(assessment, riskProfile);

		return new InvestmentRecommendations(
				portfolio.getId(),
				portfolio.getName(),
				LocalDateTime.now(),
				riskProfile,
				assessment,
				optimalAllocation,
				rebalancingRecommendations,
				newAssetSuggestions,
				actionableInsights
		);
	}

	private PortfolioAssessment assessCurrentPortfolio(List<Asset> assets, Double totalValue) {
		double value = totalValue != null ? totalValue : 0.0;
		
		Map<Asset.AssetType, Double> typeDistribution = new HashMap<>();
		if (value > 0) {
			for (Asset asset : assets) {
				double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
						(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
				double weight = assetValue / value;
				typeDistribution.merge(asset.getType(), weight, Double::sum);
			}
		}

		double diversificationScore = calculateDiversificationScore(assets, value);
		double riskScore = calculateRiskScore(assets);

		return new PortfolioAssessment(
				assets.size(),
				value,
				typeDistribution,
				diversificationScore,
				riskScore
		);
	}

	private double calculateDiversificationScore(List<Asset> assets, double totalValue) {
		if (totalValue == 0 || assets.isEmpty()) {
			return 0.0;
		}

		double herfindahl = assets.stream()
				.mapToDouble(asset -> {
					double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
							(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
					double weight = assetValue / totalValue;
					return weight * weight;
				})
				.sum();

		return (1.0 - herfindahl) * 100;
	}

	private double calculateRiskScore(List<Asset> assets) {
		if (assets.isEmpty()) {
			return 50.0;
		}
		
		// Calculate risk based on asset types
		double totalValue = assets.stream()
				.mapToDouble(a -> (a.getQuantity() != null ? a.getQuantity() : 0.0) * 
						(a.getCurrentPrice() != null ? a.getCurrentPrice() : 0.0))
				.sum();
		
		if (totalValue == 0) {
			return 50.0;
		}
		
		double weightedRisk = 0.0;
		for (Asset asset : assets) {
			double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			double weight = assetValue / totalValue;
			
			double assetRisk = switch (asset.getType()) {
				case STOCK -> 70.0;
				case BOND -> 20.0;
				case COMMODITY -> 60.0;
				case CRYPTO -> 90.0;
				default -> 50.0;
			};
			
			weightedRisk += weight * assetRisk;
		}
		
		return weightedRisk;
	}

	private Map<Long, Double> calculateOptimalAllocation(List<Asset> assets, RiskProfile riskProfile) {
		Map<Long, Double> allocation = new HashMap<>();
		
		double baseWeight = 1.0 / assets.size();
		
		for (Asset asset : assets) {
			double weight = switch (riskProfile) {
				case CONSERVATIVE -> asset.getType() == Asset.AssetType.BOND ? 
						baseWeight * 1.5 : baseWeight * 0.5;
				case MODERATE -> baseWeight;
				case AGGRESSIVE -> asset.getType() == Asset.AssetType.STOCK ? 
						baseWeight * 1.5 : baseWeight * 0.5;
			};
			allocation.put(asset.getId(), weight);
		}

		double sum = allocation.values().stream().mapToDouble(Double::doubleValue).sum();
		allocation.replaceAll((k, v) -> v / sum);

		return allocation;
	}

	private List<RebalancingRecommendation> generateRebalancingRecommendations(
			List<Asset> assets, Map<Long, Double> optimalAllocation, Double totalValue) {
		List<RebalancingRecommendation> recommendations = new ArrayList<>();
		double value = totalValue != null ? totalValue : 0.0;

		for (Asset asset : assets) {
			double currentValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			double currentWeight = value > 0 ? currentValue / value : 0.0;
			double targetWeight = optimalAllocation.getOrDefault(asset.getId(), 0.0);
			double deviation = targetWeight - currentWeight;

			if (Math.abs(deviation) > 0.05) {
				String action = deviation > 0 ? "BUY" : "SELL";
				double amount = Math.abs(deviation * value);
				double percentageDeviation = Math.abs(deviation) * 100;
				
				String reason = String.format(
						"%s %.1f%% (from %.1f%% to %.1f%%) to align with optimal allocation for %s risk profile",
						action, percentageDeviation, currentWeight * 100, targetWeight * 100, asset.getType());
				
				recommendations.add(new RebalancingRecommendation(
						asset.getTicker(),
						action,
						currentWeight,
						targetWeight,
						amount,
						reason
				));
			}
		}

		return recommendations;
	}

	private List<NewAssetSuggestion> suggestNewAssets(List<Asset> currentAssets, RiskProfile riskProfile) {
		List<NewAssetSuggestion> suggestions = new ArrayList<>();

		Map<Asset.AssetType, Long> typeCount = currentAssets.stream()
				.collect(Collectors.groupingBy(Asset::getType, Collectors.counting()));
		
		// Calculate total value for concentration analysis
		double totalValue = currentAssets.stream()
				.mapToDouble(a -> (a.getQuantity() != null ? a.getQuantity() : 0.0) * 
						(a.getCurrentPrice() != null ? a.getCurrentPrice() : 0.0))
				.sum();
		
		Map<Asset.AssetType, Double> typeConcentration = new HashMap<>();
		if (totalValue > 0) {
			for (Asset asset : currentAssets) {
				double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
						(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
				typeConcentration.merge(asset.getType(), assetValue / totalValue, Double::sum);
			}
		}

		// BOND suggestions - based on risk profile
		if (!typeCount.containsKey(Asset.AssetType.BOND) || typeCount.get(Asset.AssetType.BOND) < 2) {
			double bondWeight = switch (riskProfile) {
				case CONSERVATIVE -> 0.30;  // 30% for conservative
				case MODERATE -> 0.20;      // 20% for moderate
				case AGGRESSIVE -> 0.10;    // 10% for aggressive
			};
			
			String bondRationale = switch (riskProfile) {
				case CONSERVATIVE -> "Essential for capital preservation and stable income";
				case MODERATE -> "Provides stability and reduces portfolio volatility";
				case AGGRESSIVE -> "Adds defensive component to high-growth portfolio";
			};
			
			suggestions.add(new NewAssetSuggestion(
					"Government Bonds (Treasury/Corporate)",
					Asset.AssetType.BOND,
					bondRationale,
					bondWeight
			));
		}

		// COMMODITY suggestions - always good for diversification
		if (!typeCount.containsKey(Asset.AssetType.COMMODITY)) {
			double commodityWeight = switch (riskProfile) {
				case CONSERVATIVE -> 0.10;  // 10% for conservative
				case MODERATE -> 0.15;      // 15% for moderate
				case AGGRESSIVE -> 0.10;    // 10% for aggressive
			};
			
			suggestions.add(new NewAssetSuggestion(
					"Gold/Precious Metals ETF",
					Asset.AssetType.COMMODITY,
					"Hedge against inflation and market volatility",
					commodityWeight
			));
		}

		// CRYPTO suggestions - only for moderate/aggressive
		if ((riskProfile == RiskProfile.MODERATE || riskProfile == RiskProfile.AGGRESSIVE) &&
				(!typeCount.containsKey(Asset.AssetType.CRYPTO) || typeCount.get(Asset.AssetType.CRYPTO) == 0)) {
			double cryptoWeight = riskProfile == RiskProfile.AGGRESSIVE ? 0.10 : 0.05;
			
			String cryptoRationale = riskProfile == RiskProfile.AGGRESSIVE ?
					"High growth potential for aggressive portfolio" :
					"Small allocation for portfolio modernization";
			
			suggestions.add(new NewAssetSuggestion(
					"Bitcoin/Ethereum ETF",
					Asset.AssetType.CRYPTO,
					cryptoRationale,
					cryptoWeight
			));
		}
		
		// Additional STOCK suggestions if high concentration in one type
		double stockConcentration = typeConcentration.getOrDefault(Asset.AssetType.STOCK, 0.0);
		if (stockConcentration > 0.8 && currentAssets.size() < 5) {
			suggestions.add(new NewAssetSuggestion(
					"Diversified Index Fund (S&P 500/MSCI World)",
					Asset.AssetType.STOCK,
					String.format("Reduce concentration risk (current: %.1f%% in stocks)", stockConcentration * 100),
					0.15
			));
		}

		return suggestions;
	}

	private List<String> generateActionableInsights(PortfolioAssessment assessment, RiskProfile riskProfile) {
		List<String> insights = new ArrayList<>();

		if (assessment.diversificationScore() < 50) {
			insights.add(String.format(
					"Low diversification detected (%.1f/100). Consider adding assets from different sectors to achieve 70+ score.",
					assessment.diversificationScore()));
		} else if (assessment.diversificationScore() < 70) {
			insights.add(String.format(
					"Moderate diversification (%.1f/100). Adding 2-3 more assets would improve portfolio balance.",
					assessment.diversificationScore()));
		} else {
			insights.add(String.format(
					"Good diversification level (%.1f/100). Portfolio is well-balanced across assets.",
					assessment.diversificationScore()));
		}

		if (assessment.riskScore() > 70 && riskProfile == RiskProfile.CONSERVATIVE) {
			insights.add(String.format(
					"Portfolio risk (%.1f) exceeds conservative profile target (< 40). Reduce exposure to volatile assets.",
					assessment.riskScore()));
		} else if (assessment.riskScore() < 40 && riskProfile == RiskProfile.AGGRESSIVE) {
			insights.add(String.format(
					"Portfolio risk (%.1f) is below aggressive profile target (> 60). Consider higher-growth opportunities.",
					assessment.riskScore()));
		}

		if (assessment.numberOfAssets() < 5) {
			int assetsToAdd = 5 - assessment.numberOfAssets();
			insights.add(String.format(
					"Portfolio has %d assets. Increase diversification by adding %d more positions.",
					assessment.numberOfAssets(), assetsToAdd));
		} else if (assessment.numberOfAssets() > 20) {
			insights.add(String.format(
					"Portfolio has %d assets. Consider consolidating positions to reduce management complexity.",
					assessment.numberOfAssets()));
		}
		
		// Type concentration insights
		assessment.typeDistribution().forEach((type, weight) -> {
			if (weight > 0.7) {
				insights.add(String.format(
						"High concentration in %s (%.1f%%). Diversify into other asset types to reduce risk.",
						type, weight * 100));
			}
		});

		insights.add("Review and rebalance portfolio quarterly to maintain target allocation.");

		return insights;
	}

	public enum RiskProfile {
		CONSERVATIVE, MODERATE, AGGRESSIVE
	}

	public record PortfolioAssessment(
			int numberOfAssets,
			double totalValue,
			Map<Asset.AssetType, Double> typeDistribution,
			double diversificationScore,
			double riskScore
	) {}

	public record RebalancingRecommendation(
			String ticker,
			String action,
			double currentWeight,
			double targetWeight,
			double amount,
			String reason
	) {}

	public record NewAssetSuggestion(
			String assetName,
			Asset.AssetType type,
			String rationale,
			double suggestedWeight
	) {}

	public record InvestmentRecommendations(
			Long portfolioId,
			String portfolioName,
			LocalDateTime generatedAt,
			RiskProfile riskProfile,
			PortfolioAssessment currentAssessment,
			Map<Long, Double> optimalAllocation,
			List<RebalancingRecommendation> rebalancingRecommendations,
			List<NewAssetSuggestion> newAssetSuggestions,
			List<String> actionableInsights
	) {}
}

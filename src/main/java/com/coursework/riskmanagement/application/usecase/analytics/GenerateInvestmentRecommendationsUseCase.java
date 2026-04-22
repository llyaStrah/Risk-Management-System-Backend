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
		
		Map<Asset.AssetType, Double> typeDistribution = assets.stream()
				.collect(Collectors.groupingBy(
						Asset::getType,
						Collectors.summingDouble(a -> {
							double assetValue = (a.getQuantity() != null ? a.getQuantity() : 0.0) * 
									(a.getCurrentPrice() != null ? a.getCurrentPrice() : 0.0);
							return value > 0 ? assetValue / value : 0.0;
						})
				));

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
		return 50.0 + (Math.random() * 30);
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
				
				recommendations.add(new RebalancingRecommendation(
						asset.getTicker(),
						action,
						currentWeight,
						targetWeight,
						amount,
						"Rebalance to optimal allocation"
				));
			}
		}

		return recommendations;
	}

	private List<NewAssetSuggestion> suggestNewAssets(List<Asset> currentAssets, RiskProfile riskProfile) {
		List<NewAssetSuggestion> suggestions = new ArrayList<>();

		Map<Asset.AssetType, Long> typeCount = currentAssets.stream()
				.collect(Collectors.groupingBy(Asset::getType, Collectors.counting()));

		if (!typeCount.containsKey(Asset.AssetType.BOND) || typeCount.get(Asset.AssetType.BOND) < 2) {
			suggestions.add(new NewAssetSuggestion(
					"Government Bonds",
					Asset.AssetType.BOND,
					"Low risk, stable returns",
					0.15
			));
		}

		if (!typeCount.containsKey(Asset.AssetType.COMMODITY)) {
			suggestions.add(new NewAssetSuggestion(
					"Gold ETF",
					Asset.AssetType.COMMODITY,
					"Hedge against inflation",
					0.10
			));
		}

		if (riskProfile == RiskProfile.AGGRESSIVE && 
				(!typeCount.containsKey(Asset.AssetType.CRYPTO) || typeCount.get(Asset.AssetType.CRYPTO) == 0)) {
			suggestions.add(new NewAssetSuggestion(
					"Bitcoin/Ethereum",
					Asset.AssetType.CRYPTO,
					"High growth potential, high risk",
					0.05
			));
		}

		return suggestions;
	}

	private List<String> generateActionableInsights(PortfolioAssessment assessment, RiskProfile riskProfile) {
		List<String> insights = new ArrayList<>();

		if (assessment.diversificationScore() < 50) {
			insights.add("Low diversification detected. Consider adding assets from different sectors.");
		}

		if (assessment.riskScore() > 70 && riskProfile == RiskProfile.CONSERVATIVE) {
			insights.add("Portfolio risk exceeds conservative profile. Reduce exposure to volatile assets.");
		}

		if (assessment.numberOfAssets() < 5) {
			insights.add("Portfolio has few assets. Increase diversification by adding 3-5 more positions.");
		}

		insights.add("Review and rebalance portfolio quarterly to maintain target allocation.");
		insights.add("Monitor market conditions and adjust strategy as needed.");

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

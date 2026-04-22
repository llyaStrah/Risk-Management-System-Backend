package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OptimizePortfolioUseCase {
	private final PortfolioRepository portfolioRepository;
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public OptimizationResult execute(Long portfolioId, OptimizationStrategy strategy) {
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		List<Asset> assets = assetRepository.findByPortfolioId(portfolioId);

		if (assets.isEmpty()) {
			throw new PortfolioValidationException("Portfolio has no assets to optimize");
		}

		Map<Long, Double> currentWeights = calculateCurrentWeights(assets, portfolio.getTotalValue());
		Map<Long, Double> optimizedWeights = switch (strategy) {
			case MAXIMIZE_SHARPE_RATIO -> optimizeForSharpeRatio(assets);
			case MINIMIZE_RISK -> optimizeForMinimumRisk(assets);
			case MAXIMIZE_RETURN -> optimizeForMaximumReturn(assets);
			case EQUAL_WEIGHT -> equalWeightOptimization(assets);
		};

		double expectedReturn = calculateExpectedReturn(assets, optimizedWeights);
		double expectedRisk = calculateExpectedRisk(assets, optimizedWeights);
		double sharpeRatio = expectedReturn / (expectedRisk > 0 ? expectedRisk : 1.0);

		return new OptimizationResult(
				portfolio.getId(),
				strategy,
				currentWeights,
				optimizedWeights,
				expectedReturn,
				expectedRisk,
				sharpeRatio
		);
	}

	private Map<Long, Double> calculateCurrentWeights(List<Asset> assets, Double totalValue) {
		Map<Long, Double> weights = new HashMap<>();
		if (totalValue == null || totalValue == 0) {
			return weights;
		}
		for (Asset asset : assets) {
			double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			weights.put(asset.getId(), assetValue / totalValue);
		}
		return weights;
	}

	private Map<Long, Double> optimizeForSharpeRatio(List<Asset> assets) {
		Map<Long, Double> weights = new HashMap<>();
		int n = assets.size();
		for (Asset asset : assets) {
			weights.put(asset.getId(), 1.0 / n);
		}
		return weights;
	}

	private Map<Long, Double> optimizeForMinimumRisk(List<Asset> assets) {
		Map<Long, Double> weights = new HashMap<>();
		int n = assets.size();
		for (Asset asset : assets) {
			weights.put(asset.getId(), 1.0 / n);
		}
		return weights;
	}

	private Map<Long, Double> optimizeForMaximumReturn(List<Asset> assets) {
		Map<Long, Double> weights = new HashMap<>();
		Asset bestAsset = assets.stream()
				.max((a1, a2) -> Double.compare(
						a1.getCurrentPrice() != null ? a1.getCurrentPrice() : 0.0,
						a2.getCurrentPrice() != null ? a2.getCurrentPrice() : 0.0))
				.orElse(assets.get(0));
		
		for (Asset asset : assets) {
			weights.put(asset.getId(), asset.getId().equals(bestAsset.getId()) ? 1.0 : 0.0);
		}
		return weights;
	}

	private Map<Long, Double> equalWeightOptimization(List<Asset> assets) {
		Map<Long, Double> weights = new HashMap<>();
		double equalWeight = 1.0 / assets.size();
		for (Asset asset : assets) {
			weights.put(asset.getId(), equalWeight);
		}
		return weights;
	}

	private double calculateExpectedReturn(List<Asset> assets, Map<Long, Double> weights) {
		return assets.stream()
				.mapToDouble(asset -> {
					double weight = weights.getOrDefault(asset.getId(), 0.0);
					double price = asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0;
					return weight * price * 0.08;
				})
				.sum();
	}

	private double calculateExpectedRisk(List<Asset> assets, Map<Long, Double> weights) {
		return Math.sqrt(assets.stream()
				.mapToDouble(asset -> {
					double weight = weights.getOrDefault(asset.getId(), 0.0);
					return weight * weight * 0.15 * 0.15;
				})
				.sum());
	}

	public enum OptimizationStrategy {
		MAXIMIZE_SHARPE_RATIO,
		MINIMIZE_RISK,
		MAXIMIZE_RETURN,
		EQUAL_WEIGHT
	}

	public record OptimizationResult(
			Long portfolioId,
			OptimizationStrategy strategy,
			Map<Long, Double> currentWeights,
			Map<Long, Double> optimizedWeights,
			double expectedReturn,
			double expectedRisk,
			double sharpeRatio
	) {}
}

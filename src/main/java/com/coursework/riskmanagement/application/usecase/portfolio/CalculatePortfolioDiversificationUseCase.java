package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CalculatePortfolioDiversificationUseCase {
	private final PortfolioRepository portfolioRepository;
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public DiversificationAnalysis execute(Long portfolioId) {
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		List<Asset> assets = assetRepository.findByPortfolioId(portfolioId);

		if (assets.isEmpty()) {
			throw new PortfolioValidationException("Portfolio has no assets to analyze");
		}

		double totalValue = portfolio.getTotalValue() != null ? portfolio.getTotalValue() : 0.0;
		double herfindahlIndex = calculateHerfindahlIndex(assets, totalValue);
		Map<Asset.AssetType, Double> concentrationByType = calculateConcentrationByType(assets, totalValue);
		double diversificationEffectiveness = calculateDiversificationEffectiveness(herfindahlIndex);
		List<String> recommendations = generateRecommendations(herfindahlIndex, concentrationByType);

		return new DiversificationAnalysis(
				portfolio.getId(),
				portfolio.getName(),
				assets.size(),
				herfindahlIndex,
				concentrationByType,
				diversificationEffectiveness,
				recommendations
		);
	}

	private double calculateHerfindahlIndex(List<Asset> assets, double totalValue) {
		if (totalValue == 0) {
			return 0.0;
		}
		
		return assets.stream()
				.mapToDouble(asset -> {
					double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
							(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
					double weight = assetValue / totalValue;
					return weight * weight;
				})
				.sum();
	}

	private Map<Asset.AssetType, Double> calculateConcentrationByType(List<Asset> assets, double totalValue) {
		if (totalValue == 0) {
			return new HashMap<>();
		}
		
		return assets.stream()
				.collect(Collectors.groupingBy(
						Asset::getType,
						Collectors.summingDouble(asset -> {
							double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
									(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
							return assetValue / totalValue;
						})
				));
	}

	private double calculateDiversificationEffectiveness(double herfindahlIndex) {
		return 1.0 - herfindahlIndex;
	}

	private List<String> generateRecommendations(double herfindahlIndex, 
			Map<Asset.AssetType, Double> concentrationByType) {
		List<String> recommendations = new ArrayList<>();
		
		if (herfindahlIndex > 0.25) {
			recommendations.add("High concentration detected. Consider adding more assets to improve diversification.");
		} else if (herfindahlIndex > 0.15) {
			recommendations.add("Moderate concentration. Diversification can be improved.");
		} else {
			recommendations.add("Good diversification level achieved.");
		}
		
		concentrationByType.forEach((type, concentration) -> {
			if (concentration > 0.5) {
				recommendations.add("High concentration in " + type + " (" + 
						String.format("%.1f%%", concentration * 100) + "). Consider diversifying across asset types.");
			}
		});
		
		if (concentrationByType.size() < 3) {
			recommendations.add("Consider adding different asset types for better diversification.");
		}
		
		return recommendations;
	}

	public record DiversificationAnalysis(
			Long portfolioId,
			String portfolioName,
			int numberOfAssets,
			double herfindahlIndex,
			Map<Asset.AssetType, Double> concentrationByType,
			double diversificationEffectiveness,
			List<String> recommendations
	) {}
}

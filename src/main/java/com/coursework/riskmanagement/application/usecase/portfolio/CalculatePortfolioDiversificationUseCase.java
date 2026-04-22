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
	private final UserRepository userRepository;
	
	// Diversification thresholds
	private static final double HIGH_CONCENTRATION_THRESHOLD = 0.25;
	private static final double MODERATE_CONCENTRATION_THRESHOLD = 0.15;
	private static final double TYPE_CONCENTRATION_THRESHOLD = 0.5;
	private static final int MIN_ASSET_TYPES_FOR_DIVERSIFICATION = 3;

	@Transactional(readOnly = true)
	public DiversificationAnalysis execute(Long portfolioId) {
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

		if (assets.isEmpty()) {
			throw new PortfolioValidationException("Portfolio has no assets to analyze");
		}

		// Calculate actual total value from assets
		double totalValue = assets.stream()
				.mapToDouble(asset -> {
					double quantity = asset.getQuantity() != null ? asset.getQuantity() : 0.0;
					double price = asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0;
					return quantity * price;
				})
				.sum();
		
		if (totalValue == 0) {
			throw new PortfolioValidationException("Portfolio total value is zero");
		}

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
		
		// HHI-based recommendations with specific targets
		if (herfindahlIndex > HIGH_CONCENTRATION_THRESHOLD) {
			int suggestedAssets = (int) Math.ceil(1.0 / HIGH_CONCENTRATION_THRESHOLD) - concentrationByType.values().stream()
					.mapToInt(c -> (int) Math.ceil(c / 0.2)).sum() + 2;
			recommendations.add(String.format(
					"High concentration detected (HHI: %.2f). Consider adding %d more assets to achieve HHI < %.2f.",
					herfindahlIndex, Math.max(suggestedAssets, 3), HIGH_CONCENTRATION_THRESHOLD));
		} else if (herfindahlIndex > MODERATE_CONCENTRATION_THRESHOLD) {
			recommendations.add(String.format(
					"Moderate concentration (HHI: %.2f). Adding 2-3 more assets would improve diversification to HHI < %.2f.",
					herfindahlIndex, MODERATE_CONCENTRATION_THRESHOLD));
		} else {
			recommendations.add(String.format(
					"Good diversification level achieved (HHI: %.2f). Portfolio is well-balanced.",
					herfindahlIndex));
		}
		
		// Type concentration recommendations with specific percentages
		concentrationByType.forEach((type, concentration) -> {
			if (concentration > TYPE_CONCENTRATION_THRESHOLD) {
				double targetConcentration = TYPE_CONCENTRATION_THRESHOLD;
				double reductionNeeded = (concentration - targetConcentration) * 100;
				recommendations.add(String.format(
						"High concentration in %s (%.1f%%). Consider reducing by %.1f%% to achieve better balance (target: ≤%.0f%%).",
						type, concentration * 100, reductionNeeded, targetConcentration * 100));
			}
		});
		
		// Missing asset types recommendations
		if (concentrationByType.size() < MIN_ASSET_TYPES_FOR_DIVERSIFICATION) {
			List<Asset.AssetType> missingTypes = new ArrayList<>();
			for (Asset.AssetType type : Asset.AssetType.values()) {
				if (!concentrationByType.containsKey(type)) {
					missingTypes.add(type);
				}
			}
			
			if (!missingTypes.isEmpty()) {
				String missingTypesStr = missingTypes.stream()
						.map(Enum::name)
						.collect(Collectors.joining(", "));
				recommendations.add(String.format(
						"Portfolio lacks diversification across asset types. Consider adding: %s.",
						missingTypesStr));
			}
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

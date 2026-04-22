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

		double totalValue = portfolio.getTotalValue() != null ? portfolio.getTotalValue() : 0.0;
		double absoluteReturn = calculateAbsoluteReturn(totalValue);
		double relativeReturn = calculateRelativeReturn(absoluteReturn, totalValue);
		double volatility = calculateVolatility(assets);
		double sharpeRatio = calculateSharpeRatio(relativeReturn, volatility);
		double benchmarkReturn = 0.10;
		double alpha = relativeReturn - benchmarkReturn;
		double beta = 1.0;
		
		Map<Long, Double> assetContributions = calculateAssetContributions(assets, totalValue);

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
		return 0.15;
	}

	private double calculateSharpeRatio(double returnRate, double volatility) {
		double riskFreeRate = 0.03;
		return volatility > 0 ? (returnRate - riskFreeRate) / volatility : 0.0;
	}

	private Map<Long, Double> calculateAssetContributions(List<Asset> assets, double totalValue) {
		Map<Long, Double> contributions = new HashMap<>();
		if (totalValue == 0) {
			return contributions;
		}
		
		for (Asset asset : assets) {
			double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			double weight = assetValue / totalValue;
			double assetReturn = 0.08;
			contributions.put(asset.getId(), weight * assetReturn);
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
			Map<Long, Double> assetContributions
	) {}
}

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

@Service
@RequiredArgsConstructor
public class RebalancePortfolioUseCase {
	private final PortfolioRepository portfolioRepository;
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public RebalancingPlan execute(Long portfolioId, Map<Long, Double> targetWeights) {
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		List<Asset> assets = assetRepository.findByPortfolioId(portfolioId);

		if (assets.isEmpty()) {
			throw new PortfolioValidationException("Portfolio has no assets to rebalance");
		}

		double totalValue = portfolio.getTotalValue() != null ? portfolio.getTotalValue() : 0.0;
		Map<Long, Double> currentWeights = calculateCurrentWeights(assets, totalValue);
		Map<Long, Double> deviations = calculateDeviations(currentWeights, targetWeights);
		List<Transaction> transactions = generateTransactions(assets, currentWeights, targetWeights, totalValue);
		double transactionCosts = calculateTransactionCosts(transactions);
		double taxImpact = calculateTaxImpact(transactions);

		return new RebalancingPlan(
				portfolio.getId(),
				currentWeights,
				targetWeights,
				deviations,
				transactions,
				transactionCosts,
				taxImpact,
				totalValue
		);
	}

	private Map<Long, Double> calculateCurrentWeights(List<Asset> assets, double totalValue) {
		Map<Long, Double> weights = new HashMap<>();
		if (totalValue == 0) {
			return weights;
		}
		for (Asset asset : assets) {
			double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
					(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
			weights.put(asset.getId(), assetValue / totalValue);
		}
		return weights;
	}

	private Map<Long, Double> calculateDeviations(Map<Long, Double> current, Map<Long, Double> target) {
		Map<Long, Double> deviations = new HashMap<>();
		for (Long assetId : target.keySet()) {
			double currentWeight = current.getOrDefault(assetId, 0.0);
			double targetWeight = target.get(assetId);
			deviations.put(assetId, targetWeight - currentWeight);
		}
		return deviations;
	}

	private List<Transaction> generateTransactions(List<Asset> assets, Map<Long, Double> current, 
			Map<Long, Double> target, double totalValue) {
		List<Transaction> transactions = new ArrayList<>();
		
		for (Asset asset : assets) {
			double currentWeight = current.getOrDefault(asset.getId(), 0.0);
			double targetWeight = target.getOrDefault(asset.getId(), 0.0);
			double deviation = targetWeight - currentWeight;
			
			if (Math.abs(deviation) > 0.01) {
				double valueChange = deviation * totalValue;
				double price = asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0;
				double quantityChange = price > 0 ? valueChange / price : 0.0;
				
				transactions.add(new Transaction(
						asset.getId(),
						asset.getTicker(),
						quantityChange > 0 ? TransactionType.BUY : TransactionType.SELL,
						Math.abs(quantityChange),
						price,
						Math.abs(valueChange)
				));
			}
		}
		
		return transactions;
	}

	private double calculateTransactionCosts(List<Transaction> transactions) {
		return transactions.stream()
				.mapToDouble(t -> t.value() * 0.001)
				.sum();
	}

	private double calculateTaxImpact(List<Transaction> transactions) {
		return transactions.stream()
				.filter(t -> t.type() == TransactionType.SELL)
				.mapToDouble(t -> t.value() * 0.15)
				.sum();
	}

	public enum TransactionType {
		BUY, SELL
	}

	public record Transaction(
			Long assetId,
			String ticker,
			TransactionType type,
			double quantity,
			double price,
			double value
	) {}

	public record RebalancingPlan(
			Long portfolioId,
			Map<Long, Double> currentWeights,
			Map<Long, Double> targetWeights,
			Map<Long, Double> deviations,
			List<Transaction> transactions,
			double transactionCosts,
			double taxImpact,
			double totalValue
	) {}
}

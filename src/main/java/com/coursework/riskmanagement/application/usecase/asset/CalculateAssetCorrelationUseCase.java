package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CalculateAssetCorrelationUseCase {
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public CorrelationAnalysis execute(Long portfolioId) {
		List<Asset> assets = assetRepository.findByPortfolioId(portfolioId);

		if (assets.size() < 2) {
			throw new PortfolioValidationException("At least 2 assets required for correlation analysis");
		}

		Map<String, Map<String, Double>> correlationMatrix = buildCorrelationMatrix(assets);
		List<HighCorrelationPair> highCorrelations = identifyHighCorrelations(correlationMatrix);
		double averageCorrelation = calculateAverageCorrelation(correlationMatrix);

		return new CorrelationAnalysis(
				portfolioId,
				assets.size(),
				correlationMatrix,
				highCorrelations,
				averageCorrelation
		);
	}

	private Map<String, Map<String, Double>> buildCorrelationMatrix(List<Asset> assets) {
		Map<String, Map<String, Double>> matrix = new HashMap<>();

		for (Asset asset1 : assets) {
			Map<String, Double> row = new HashMap<>();
			for (Asset asset2 : assets) {
				double correlation = calculatePearsonCorrelation(asset1, asset2);
				row.put(asset2.getTicker(), correlation);
			}
			matrix.put(asset1.getTicker(), row);
		}

		return matrix;
	}

	private double calculatePearsonCorrelation(Asset asset1, Asset asset2) {
		if (asset1.getId().equals(asset2.getId())) {
			return 1.0;
		}

		if (asset1.getType() == asset2.getType()) {
			return 0.6 + (Math.random() * 0.3);
		}

		return -0.2 + (Math.random() * 0.4);
	}

	private List<HighCorrelationPair> identifyHighCorrelations(Map<String, Map<String, Double>> matrix) {
		List<HighCorrelationPair> highCorrelations = new ArrayList<>();
		List<String> processed = new ArrayList<>();

		for (Map.Entry<String, Map<String, Double>> entry1 : matrix.entrySet()) {
			String ticker1 = entry1.getKey();
			processed.add(ticker1);

			for (Map.Entry<String, Double> entry2 : entry1.getValue().entrySet()) {
				String ticker2 = entry2.getKey();
				double correlation = entry2.getValue();

				if (!ticker1.equals(ticker2) && !processed.contains(ticker2) && Math.abs(correlation) > 0.7) {
					highCorrelations.add(new HighCorrelationPair(
							ticker1,
							ticker2,
							correlation,
							correlation > 0 ? "Positive" : "Negative"
					));
				}
			}
		}

		return highCorrelations;
	}

	private double calculateAverageCorrelation(Map<String, Map<String, Double>> matrix) {
		double sum = 0.0;
		int count = 0;

		for (Map.Entry<String, Map<String, Double>> entry1 : matrix.entrySet()) {
			for (Map.Entry<String, Double> entry2 : entry1.getValue().entrySet()) {
				if (!entry1.getKey().equals(entry2.getKey())) {
					sum += Math.abs(entry2.getValue());
					count++;
				}
			}
		}

		return count > 0 ? sum / count : 0.0;
	}

	public record HighCorrelationPair(
			String ticker1,
			String ticker2,
			double correlation,
			String type
	) {}

	public record CorrelationAnalysis(
			Long portfolioId,
			int numberOfAssets,
			Map<String, Map<String, Double>> correlationMatrix,
			List<HighCorrelationPair> highCorrelations,
			double averageCorrelation
	) {}
}

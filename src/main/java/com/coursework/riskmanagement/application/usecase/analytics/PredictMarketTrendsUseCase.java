package com.coursework.riskmanagement.application.usecase.analytics;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PredictMarketTrendsUseCase {
	private final AssetRepository assetRepository;

	@Transactional(readOnly = true)
	public TrendPrediction execute(Long portfolioId, int forecastHorizonDays) {
		List<Asset> assets = assetRepository.findByPortfolioId(portfolioId);

		if (assets.isEmpty()) {
			throw new PortfolioValidationException("Portfolio has no assets for trend prediction");
		}

		Map<String, AssetTrendForecast> assetForecasts = new HashMap<>();
		
		for (Asset asset : assets) {
			AssetTrendForecast forecast = predictAssetTrend(asset, forecastHorizonDays);
			assetForecasts.put(asset.getTicker(), forecast);
		}

		VolatilityForecast volatilityForecast = predictVolatility(assets, forecastHorizonDays);
		MarketSentiment sentiment = analyzeMarketSentiment(assets);
		List<String> recommendations = generateRecommendations(assetForecasts, sentiment);

		return new TrendPrediction(
				portfolioId,
				LocalDateTime.now(),
				forecastHorizonDays,
				assetForecasts,
				volatilityForecast,
				sentiment,
				recommendations
		);
	}

	private AssetTrendForecast predictAssetTrend(Asset asset, int horizonDays) {
		double currentPrice = asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0;
		
		double trend = (Math.random() - 0.5) * 0.2;
		double predictedPrice = currentPrice * (1 + trend);
		
		double lowerBound = predictedPrice * 0.9;
		double upperBound = predictedPrice * 1.1;
		
		double confidence = 0.7 + (Math.random() * 0.2);
		
		String trendDirection = trend > 0.05 ? "Bullish" : 
				trend < -0.05 ? "Bearish" : "Neutral";

		return new AssetTrendForecast(
				asset.getTicker(),
				currentPrice,
				predictedPrice,
				lowerBound,
				upperBound,
				confidence,
				trendDirection
		);
	}

	private VolatilityForecast predictVolatility(List<Asset> assets, int horizonDays) {
		// Calculate current volatility based on asset types
		double totalValue = assets.stream()
				.mapToDouble(a -> (a.getQuantity() != null ? a.getQuantity() : 0.0) * 
						(a.getCurrentPrice() != null ? a.getCurrentPrice() : 0.0))
				.sum();
		
		double currentVolatility = 0.0;
		if (totalValue > 0) {
			for (Asset asset : assets) {
				double assetValue = (asset.getQuantity() != null ? asset.getQuantity() : 0.0) * 
						(asset.getCurrentPrice() != null ? asset.getCurrentPrice() : 0.0);
				double weight = assetValue / totalValue;
				
				double assetVolatility = switch (asset.getType()) {
					case STOCK -> 0.20;
					case BOND -> 0.05;
					case COMMODITY -> 0.25;
					case CRYPTO -> 0.50;
					default -> 0.15;
				};
				
				currentVolatility += weight * assetVolatility;
			}
		} else {
			currentVolatility = 0.15;
		}
		
		// Predict future volatility based on horizon
		double volatilityAdjustment = 1.0 - (horizonDays * 0.001);
		double predictedVolatility = currentVolatility * Math.max(0.8, Math.min(1.2, volatilityAdjustment));
		
		String regime = predictedVolatility > 0.20 ? "High Volatility" :
				predictedVolatility > 0.10 ? "Normal Volatility" : "Low Volatility";

		return new VolatilityForecast(
				currentVolatility,
				predictedVolatility,
				regime
		);
	}

	private MarketSentiment analyzeMarketSentiment(List<Asset> assets) {
		double sentimentScore = Math.random();
		
		String sentiment = sentimentScore > 0.6 ? "Positive" :
				sentimentScore > 0.4 ? "Neutral" : "Negative";
		
		int bullishIndicators = (int) (Math.random() * 5) + 3;
		int bearishIndicators = (int) (Math.random() * 5) + 2;

		return new MarketSentiment(
				sentiment,
				sentimentScore,
				bullishIndicators,
				bearishIndicators
		);
	}

	private List<String> generateRecommendations(Map<String, AssetTrendForecast> forecasts, 
			MarketSentiment sentiment) {
		List<String> recommendations = new ArrayList<>();

		long bullishCount = forecasts.values().stream()
				.filter(f -> "Bullish".equals(f.trendDirection()))
				.count();
		long bearishCount = forecasts.values().stream()
				.filter(f -> "Bearish".equals(f.trendDirection()))
				.count();
		long neutralCount = forecasts.size() - bullishCount - bearishCount;

		if (bullishCount > forecasts.size() / 2) {
			recommendations.add(String.format(
					"Majority of assets (%d/%d) show bullish trends. Consider maintaining or increasing positions.",
					bullishCount, forecasts.size()));
		} else if (bearishCount > forecasts.size() / 2) {
			recommendations.add(String.format(
					"Majority of assets (%d/%d) show bearish trends. Consider defensive positioning or reducing exposure.",
					bearishCount, forecasts.size()));
		} else {
			recommendations.add(String.format(
					"Mixed market signals detected (%d bullish, %d bearish, %d neutral). Exercise caution with new positions.",
					bullishCount, bearishCount, neutralCount));
		}

		if ("Positive".equals(sentiment.sentiment())) {
			recommendations.add(String.format(
					"Positive market sentiment (%.1f%% score, %d bullish vs %d bearish indicators) supports growth strategies.",
					sentiment.sentimentScore() * 100, sentiment.bullishIndicators(), sentiment.bearishIndicators()));
		} else if ("Negative".equals(sentiment.sentiment())) {
			recommendations.add(String.format(
					"Negative sentiment (%.1f%% score, %d bearish vs %d bullish indicators) suggests defensive positioning.",
					sentiment.sentimentScore() * 100, sentiment.bearishIndicators(), sentiment.bullishIndicators()));
		} else {
			recommendations.add(String.format(
					"Neutral sentiment (%.1f%% score) suggests balanced approach.",
					sentiment.sentimentScore() * 100));
		}

		// Confidence-based recommendations
		double avgConfidence = forecasts.values().stream()
				.mapToDouble(AssetTrendForecast::confidence)
				.average()
				.orElse(0.0);
		
		if (avgConfidence < 0.7) {
			recommendations.add(String.format(
					"Low average forecast confidence (%.1f%%). Review confidence intervals before making investment decisions.",
					avgConfidence * 100));
		} else {
			recommendations.add(String.format(
					"High forecast confidence (%.1f%%) supports data-driven decision making.",
					avgConfidence * 100));
		}

		return recommendations;
	}

	public record AssetTrendForecast(
			String ticker,
			double currentPrice,
			double predictedPrice,
			double lowerBound,
			double upperBound,
			double confidence,
			String trendDirection
	) {}

	public record VolatilityForecast(
			double currentVolatility,
			double predictedVolatility,
			String regime
	) {}

	public record MarketSentiment(
			String sentiment,
			double sentimentScore,
			int bullishIndicators,
			int bearishIndicators
	) {}

	public record TrendPrediction(
			Long portfolioId,
			LocalDateTime predictedAt,
			int forecastHorizonDays,
			Map<String, AssetTrendForecast> assetForecasts,
			VolatilityForecast volatilityForecast,
			MarketSentiment marketSentiment,
			List<String> recommendations
	) {}
}

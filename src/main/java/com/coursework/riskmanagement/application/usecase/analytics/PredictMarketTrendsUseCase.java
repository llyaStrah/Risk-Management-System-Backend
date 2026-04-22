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
		double currentVolatility = 0.15;
		double predictedVolatility = currentVolatility * (0.9 + Math.random() * 0.2);
		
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

		if (bullishCount > forecasts.size() / 2) {
			recommendations.add("Majority of assets show bullish trends. Consider maintaining or increasing positions.");
		} else {
			recommendations.add("Mixed market signals detected. Exercise caution with new positions.");
		}

		if ("Positive".equals(sentiment.sentiment())) {
			recommendations.add("Positive market sentiment supports growth strategies.");
		} else if ("Negative".equals(sentiment.sentiment())) {
			recommendations.add("Negative sentiment suggests defensive positioning.");
		}

		recommendations.add("Monitor volatility forecasts for risk management.");
		recommendations.add("Review confidence intervals before making investment decisions.");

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

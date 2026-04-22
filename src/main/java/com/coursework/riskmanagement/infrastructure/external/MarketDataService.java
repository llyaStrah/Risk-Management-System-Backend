package com.coursework.riskmanagement.infrastructure.external;

import com.coursework.riskmanagement.domain.model.Asset;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class MarketDataService {

	private final AlphaVantageAdapter alphaVantageAdapter;

	public Double fetchAssetPrice(Asset asset) {
		return switch (asset.getType()) {
			case STOCK, BOND, CRYPTO -> alphaVantageAdapter.getCurrentPrice(asset.getTicker());
			case COMMODITY -> fetchCommodityPrice(asset.getTicker());
		};
	}

	public Map<String, Double> fetchHistoricalPrices(String ticker, Asset.AssetType type, int days) {
		return switch (type) {
			case STOCK, BOND, CRYPTO -> new HashMap<>();
			case COMMODITY -> fetchCommodityHistoricalPrices(ticker, days);
		};
	}

	public Map<String, Double> fetchMultipleAssetPrices(List<Asset> assets) {
		Map<String, Double> prices = new HashMap<>();
		
		for (Asset asset : assets) {
			try {
				Double price = fetchAssetPrice(asset);
				prices.put(asset.getTicker(), price);
				
				Thread.sleep(200);
				
			} catch (Exception e) {
				log.error("Error fetching price for {}: {}", asset.getTicker(), e.getMessage());
				prices.put(asset.getTicker(), asset.getCurrentPrice());
			}
		}
		
		return prices;
	}

	private Double fetchCommodityPrice(String ticker) {
		log.debug("Fetching commodity price for: {}", ticker);
		return 50.0 + (Math.random() * 100);
	}

	private Map<String, Double> fetchCryptoHistoricalPrices(String ticker, int days) {
		log.debug("Fetching crypto historical prices for: {} ({} days)", ticker, days);
		return new HashMap<>();
	}

	private Map<String, Double> fetchCommodityHistoricalPrices(String ticker, int days) {
		log.debug("Fetching commodity historical prices for: {} ({} days)", ticker, days);
		Map<String, Double> prices = new HashMap<>();
		double basePrice = 75.0;
		
		for (int i = 0; i < days; i++) {
			String date = String.format("2024-01-%02d", (days - i));
			double variation = (Math.random() - 0.5) * 0.03 * basePrice;
			prices.put(date, basePrice + variation);
		}
		
		return prices;
	}
}

package com.coursework.riskmanagement.application.port;

import java.time.LocalDate;
import java.util.Map;

public interface ExternalMarketDataPort {
	
	/**
	 * Get current price for a stock ticker
	 * @param ticker Stock ticker symbol (e.g., "AAPL", "GOOGL")
	 * @return Current price
	 */
	Double getCurrentPrice(String ticker);
	
	/**
	 * Get historical prices for a stock ticker
	 * @param ticker Stock ticker symbol
	 * @param startDate Start date for historical data
	 * @param endDate End date for historical data
	 * @return Map of date to price
	 */
	Map<LocalDate, Double> getHistoricalPrices(String ticker, LocalDate startDate, LocalDate endDate);
	
	/**
	 * Get intraday prices for a stock ticker
	 * @param ticker Stock ticker symbol
	 * @param interval Interval (1min, 5min, 15min, 30min, 60min)
	 * @return Map of timestamp to price
	 */
	Map<String, Double> getIntradayPrices(String ticker, String interval);
	
	/**
	 * Check if the external API is available
	 * @return true if API is reachable
	 */
	boolean isAvailable();
}

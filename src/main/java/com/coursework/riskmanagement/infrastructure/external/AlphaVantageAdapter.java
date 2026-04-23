package com.coursework.riskmanagement.infrastructure.external;

import com.coursework.riskmanagement.application.port.ExternalMarketDataPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlphaVantageAdapter implements ExternalMarketDataPort {
	
	private final RestTemplate restTemplate;
	private final ObjectMapper objectMapper;
	
	@Value("${external.api.alpha-vantage.key:demo}")
	private String apiKey;
	
	@Value("${external.api.alpha-vantage.url:https://www.alphavantage.co/query}")
	private String apiUrl;
	
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	
	@Override
	public Double getCurrentPrice(String ticker) {
		try {
			log.info("Fetching current price for ticker: {}", ticker);
			
			if (apiKey.equals("demo")) {
				log.warn("Using demo API key, returning mock price for {}", ticker);
				return getMockPrice(ticker);
			}
			
			if (isCryptoCurrency(ticker)) {
				return getCryptoPrice(ticker);
			}
			
			String url = String.format("%s?function=GLOBAL_QUOTE&symbol=%s&apikey=%s",
					apiUrl, ticker, apiKey);
			
			String response = restTemplate.getForObject(url, String.class);
			log.debug("Alpha Vantage API response for {}: {}", ticker, response);
			JsonNode root = objectMapper.readTree(response);
			
			if (root.has("Note") || root.has("Error Message")) {
				log.warn("Alpha Vantage API error or rate limit for ticker {}: {}", 
						ticker, root.has("Note") ? root.get("Note").asText() : root.get("Error Message").asText());
				return getMockPrice(ticker);
			}
			
			JsonNode globalQuote = root.get("Global Quote");
			if (globalQuote != null && globalQuote.has("05. price")) {
				double price = globalQuote.get("05. price").asDouble();
				log.info("Successfully fetched price for {} from API: ${}", ticker, price);
				return price;
			} else {
				log.warn("Global Quote structure not found for {}. Full response: {}", ticker, root.toPrettyString());
			}
			
			log.warn("No price data found for ticker: {}, using mock price", ticker);
			return getMockPrice(ticker);
			
		} catch (Exception e) {
			log.error("Error fetching current price for ticker {}: {}, using mock price", ticker, e.getMessage());
			return getMockPrice(ticker);
		}
	}
	
	private boolean isCryptoCurrency(String ticker) {
		String upper = ticker.toUpperCase();
		return upper.equals("BTC") || upper.equals("ETH") || upper.equals("USDT") || 
			   upper.equals("BNB") || upper.equals("XRP") || upper.equals("ADA") ||
			   upper.equals("DOGE") || upper.equals("SOL") || upper.equals("DOT");
	}
	
	private Double getCryptoPrice(String ticker) {
		try {
			String url = String.format("%s?function=CURRENCY_EXCHANGE_RATE&from_currency=%s&to_currency=USD&apikey=%s",
					apiUrl, ticker, apiKey);
			
			String response = restTemplate.getForObject(url, String.class);
			JsonNode root = objectMapper.readTree(response);
			
			if (root.has("Note") || root.has("Error Message")) {
				log.warn("Alpha Vantage API error for crypto {}, using mock price", ticker);
				return getMockPrice(ticker);
			}
			
			JsonNode exchangeRate = root.get("Realtime Currency Exchange Rate");
			if (exchangeRate != null && exchangeRate.has("5. Exchange Rate")) {
				double price = exchangeRate.get("5. Exchange Rate").asDouble();
				log.info("Current crypto price for {}: {}", ticker, price);
				return price;
			}
			
			log.warn("No crypto price data found for {}, using mock price", ticker);
			return getMockPrice(ticker);
			
		} catch (Exception e) {
			log.error("Error fetching crypto price for {}: {}, using mock price", ticker, e.getMessage());
			return getMockPrice(ticker);
		}
	}
	
	private Double getMockPrice(String ticker) {
		return switch (ticker.toUpperCase()) {
			case "AAPL" -> 235.00;
			case "GOOGL" -> 145.00;
			case "MSFT" -> 425.00;
			case "TSLA" -> 250.00;
			case "AMZN" -> 185.00;
			case "NVDA" -> 485.00;
			case "META" -> 495.00;
			case "NFLX" -> 680.00;
			case "AMD" -> 165.00;
			case "INTC" -> 45.00;
			case "BTC" -> 67500.00;
			case "ETH" -> 3200.00;
			case "USDT" -> 1.00;
			case "BNB" -> 580.00;
			case "XRP" -> 0.52;
			case "ADA" -> 0.45;
			case "DOGE" -> 0.08;
			case "SOL" -> 145.00;
			case "DOT" -> 7.20;
			case "GLD", "GOLD" -> 2050.00;
			case "SLV", "SILVER" -> 24.50;
			case "OIL", "USO" -> 78.30;
			case "TLT", "BOND" -> 95.50;
			case "AGG" -> 102.30;
			case "SPY" -> 520.00;
			case "QQQ" -> 450.00;
			case "DAX" -> 50.00;
			default -> 100.0;
		};
	}
	
	@Override
	public Map<LocalDate, Double> getHistoricalPrices(String ticker, LocalDate startDate, LocalDate endDate) {
		Map<LocalDate, Double> prices = new HashMap<>();
		
		try {
			log.info("Fetching historical prices for ticker: {} from {} to {}", ticker, startDate, endDate);
			
			String url = String.format("%s?function=TIME_SERIES_DAILY&symbol=%s&outputsize=full&apikey=%s",
					apiUrl, ticker, apiKey);
			
			String response = restTemplate.getForObject(url, String.class);
			JsonNode root = objectMapper.readTree(response);
			
			// Check for error or rate limit
			if (root.has("Note") || root.has("Error Message")) {
				log.warn("Alpha Vantage API error or rate limit for ticker {}", ticker);
				return prices;
			}
			
			JsonNode timeSeries = root.get("Time Series (Daily)");
			if (timeSeries != null) {
				timeSeries.fields().forEachRemaining(entry -> {
					try {
						LocalDate date = LocalDate.parse(entry.getKey(), DATE_FORMATTER);
						if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
							double closePrice = entry.getValue().get("4. close").asDouble();
							prices.put(date, closePrice);
						}
					} catch (Exception e) {
						log.debug("Error parsing date {}: {}", entry.getKey(), e.getMessage());
					}
				});
				
				log.info("Fetched {} historical prices for {}", prices.size(), ticker);
			}
			
		} catch (Exception e) {
			log.error("Error fetching historical prices for ticker {}: {}", ticker, e.getMessage());
		}
		
		return prices;
	}
	
	@Override
	public Map<String, Double> getIntradayPrices(String ticker, String interval) {
		Map<String, Double> prices = new HashMap<>();
		
		try {
			log.info("Fetching intraday prices for ticker: {} with interval: {}", ticker, interval);
			
			String url = String.format("%s?function=TIME_SERIES_INTRADAY&symbol=%s&interval=%s&apikey=%s",
					apiUrl, ticker, interval, apiKey);
			
			String response = restTemplate.getForObject(url, String.class);
			JsonNode root = objectMapper.readTree(response);
			
			// Check for error or rate limit
			if (root.has("Note") || root.has("Error Message")) {
				log.warn("Alpha Vantage API error or rate limit for ticker {}", ticker);
				return prices;
			}
			
			String timeSeriesKey = "Time Series (" + interval + ")";
			JsonNode timeSeries = root.get(timeSeriesKey);
			
			if (timeSeries != null) {
				timeSeries.fields().forEachRemaining(entry -> {
					try {
						String timestamp = entry.getKey();
						double closePrice = entry.getValue().get("4. close").asDouble();
						prices.put(timestamp, closePrice);
					} catch (Exception e) {
						log.debug("Error parsing timestamp {}: {}", entry.getKey(), e.getMessage());
					}
				});
				
				log.info("Fetched {} intraday prices for {}", prices.size(), ticker);
			}
			
		} catch (Exception e) {
			log.error("Error fetching intraday prices for ticker {}: {}", ticker, e.getMessage());
		}
		
		return prices;
	}
	
	@Override
	public boolean isAvailable() {
		try {
			String url = String.format("%s?function=GLOBAL_QUOTE&symbol=IBM&apikey=%s", apiUrl, apiKey);
			String response = restTemplate.getForObject(url, String.class);
			JsonNode root = objectMapper.readTree(response);
			
			// If we get a valid response (even if rate limited), API is available
			return root != null;
			
		} catch (Exception e) {
			log.error("Alpha Vantage API is not available: {}", e.getMessage());
			return false;
		}
	}
}
